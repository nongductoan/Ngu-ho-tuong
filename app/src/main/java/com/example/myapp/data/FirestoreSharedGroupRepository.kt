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
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class FirestoreSharedGroupRepository(
    private val firestore: FirebaseFirestore,
    private val auth: AuthRepository
) : SharedGroupRepository {
    companion object {
        private const val COLLECTION_GROUPS =
            "sharedGroups"

        private const val COLLECTION_EXPENSES =
            "expenses"

        private const val FIELD_MEMBER_UIDS =
            "memberUids"
    }

    override fun observeExpenses(groupId: String): Flow<List<SharedExpense>> {
        if (groupId.isBlank()) return flowOf(emptyList())
        return firestore
            .collection(COLLECTION_GROUPS)
            .document(groupId)
            .collection(COLLECTION_EXPENSES)
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.map { doc ->
                    SharedExpense.fromDocument(doc.id, doc.data.orEmpty())
                }.sortedByDescending { it.createdAt }
            }
    }

    override suspend fun addExpense(
        groupId: String,
        title: String,
        amount: Long,
        paidByUid: String,
        participantUids: List<String>,
        categoryId: String,
    ): String? {
        val trimmed = title.trim()
        if (groupId.isBlank()) return "Nhóm không hợp lệ"
        if (trimmed.isEmpty()) return "Vui lòng nhập tên khoản chi"
        if (amount <= 0) return "Số tiền phải lớn hơn 0"
        if (paidByUid.isBlank() || participantUids.isEmpty()) return "Thiếu thông tin người tham gia"

        return try {
            val expense = SharedExpense(
                id = "",
                title = trimmed,
                amount = amount,
                paidByUid = paidByUid,
                participantUids = participantUids,
                categoryId = categoryId.ifBlank { "food" },
                createdAt = System.currentTimeMillis(),
            )
            firestore
                .collection(COLLECTION_GROUPS)
                .document(groupId)
                .collection(COLLECTION_EXPENSES)
                .add(expense.toDocument())
                .await()
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.message ?: "Không thể thêm khoản chi"
        }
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
                if (
                    snapshot.metadata.isFromCache ||
                    snapshot.metadata.hasPendingWrites()
                ) {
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

    override suspend fun createGroup(
        name: String
    ): String? {

        val session = auth.session.value
            ?: return "Vui lòng đăng nhập lại"

        val uid = session.uid

        val groupName = name.trim()

        if (uid.isBlank()) {
            return "Tài khoản không hợp lệ"
        }

        if (groupName.isBlank()) {
            return "Vui lòng nhập tên nhóm"
        }

        if (groupName.length > 100) {
            return "Tên nhóm tối đa 100 ký tự"
        }

        return try {

            // Tạo ID tài liệu tự động
            val document = firestore
                .collection(COLLECTION_GROUPS)
                .document()

            // Dữ liệu gửi lên Firestore
            val groupData = mapOf(
                "name" to groupName,
                "ownerUid" to uid,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp()
            )

            // Ghi dữ liệu lên máy chủ
            firestore.runTransaction { transaction ->

                transaction.set(
                    document,
                    groupData
                )

                Unit

            }.await()

            null

        } catch (e: CancellationException) {

            throw e

        } catch (e: FirebaseFirestoreException) {

            getErrorMessage(e)

        } catch (e: Exception) {

            "Không thể tạo nhóm trực tuyến"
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
                        "Không thể thực hiện thao tác với nhóm"
                }
            }

            is IllegalArgumentException ->
                error.message ?: "Dữ liệu nhóm không hợp lệ"

            else ->
                "Đã xảy ra lỗi khi tải dữ liệu nhóm"
        }
    }
}