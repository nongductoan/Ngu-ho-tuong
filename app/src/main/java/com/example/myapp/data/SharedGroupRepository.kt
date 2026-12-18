package com.example.myapp.data

import kotlinx.coroutines.flow.Flow

// Trạng thái tải danh sách nhóm trực tuyến
sealed interface SharedGroupsState {
    // Chưa đăng nhập
    data object SignedOut : SharedGroupsState

    // Đang tải dữ liệu
    data object Loading : SharedGroupsState

    // Đang chờ dữ liệu được xác nhận từ máy chủ
    data object WaitingForServer : SharedGroupsState

    // Tải dữ liệu thành công
    data class Success(
        val groups: List<SharedGroup>
    ) : SharedGroupsState

    // Xảy ra lỗi
    data class Error(
        val message: String
    ) : SharedGroupsState
}

// Giao diện truy cập dữ liệu nhóm trực tuyến
interface SharedGroupRepository {

    // Theo dõi danh sách nhóm của người dùng
    fun observeMyGroups(): Flow<SharedGroupsState>

    // Tạo nhóm trực tuyến
    suspend fun createGroup(
        name: String
    ): String?

    // Theo dõi danh sách chi tiêu của nhóm trực tuyến
    fun observeExpenses(groupId: String): Flow<List<SharedExpense>>

    // Thêm khoản chi tiêu vào nhóm trực tuyến
    suspend fun addExpense(
        groupId: String,
        title: String,
        amount: Long,
        paidByUid: String,
        participantUids: List<String>,
        categoryId: String = "food",
    ): String?
}