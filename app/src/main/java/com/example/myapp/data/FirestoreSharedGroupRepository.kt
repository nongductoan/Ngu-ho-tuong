package com.example.myapp.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class FirestoreSharedGroupRepository(
    private val firestore: FirebaseFirestore,
    private val auth: AuthRepository
) : SharedGroupRepository {
    companion object {
        private const val COLLECTION_GROUPS =
            "sharedGroups"

        private const val FIELD_MEMBER_UIDS =
            "memberUids"
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeMyGroups(): Flow<SharedGroupsState> {
        return auth.session
            .map { session ->
                session?.uid
            }
            .distinctUntilChanged()
            .flatMapLatest { uid ->
                if (uid.isNullOrBlank()) {
                    flowOf(SharedGroupsState.SignedOut)

                } else {
                    observeGroupsByUid(uid)
                }
            }
    }

    private fun observeGroupsByUid(
        uid: String
    ): Flow<SharedGroupsState> {
        return firestore
            .collection(COLLECTION_GROUPS)
            .whereArrayContains(
                FIELD_MEMBER_UIDS,
                uid
            )
            .snapshots(MetadataChanges.INCLUDE)
            .map<QuerySnapshot, SharedGroupsState> { snapshot ->
                if (snapshot.metadata.isFromCache) {
                    return@map SharedGroupsState.WaitingForServer
                }

                val groups = snapshot.documents.map { document ->
                    val fields = requireNotNull(document.data) {
                        "Không đọc được dữ liệu nhóm"
                    }

                    val group = SharedGroup.fromDocument(
                        id = document.id,
                        fields = fields
                    )

                    require(group.isMember(uid)) {
                        "Tài khoản không thuộc nhóm"
                    }

                    group
                }

                SharedGroupsState.Success(
                    groups = groups.sortedBy {
                        it.name.lowercase()
                    }
                )
            }

            .onStart {
                emit(SharedGroupsState.Loading)
            }

            .catch { error ->

                emit(
                    SharedGroupsState.Error(
                        message = getErrorMessage(error)
                    )
                )
            }
    }

    private fun getErrorMessage(
        error: Throwable
    ): String {
        return when (error) {
            is FirebaseFirestoreException -> {
                when (error.code) {
                    FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                        "Bạn không có quyền truy cập dữ liệu nhóm"

                    FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                        "Vui lòng đăng nhập lại"

                    FirebaseFirestoreException.Code.UNAVAILABLE ->
                        "Không thể kết nối máy chủ"

                    FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                        "Kết nối quá thời gian chờ"

                    else ->
                        "Không thể tải danh sách nhóm"
                }
            }

            is IllegalArgumentException ->
                error.message ?: "Dữ liệu nhóm không hợp lệ"

            else ->
                "Đã xảy ra lỗi khi tải dữ liệu nhóm"
        }
    }
}