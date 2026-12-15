package com.example.myapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapp.data.FinanceRepository
import com.example.myapp.data.Group
import com.example.myapp.data.GroupExpense
import com.example.myapp.data.Transfer
import com.example.myapp.domain.Catalog
import com.example.myapp.data.AuthRepository
import java.util.UUID
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.SharedGroupRepository
import kotlinx.coroutines.launch

class GroupsViewModel(
    finance: FinanceRepository,
    private val sharedGroups: SharedGroupRepository
) : ViewModel() {
    // Dữ liệu cục bộ
    val data = finance.data

    // Dữ liệu nhóm trực tuyến
    val onlineGroups = sharedGroups.observeMyGroups()

    var onlineDialogOpen by mutableStateOf(false)
        private set

    var onlineGroupName by mutableStateOf("")
        private set

    var onlineGroupError by mutableStateOf<String?>(null)
        private set

    var isCreatingGroup by mutableStateOf(false)
        private set

    fun openOnlineGroupDialog() {

        if (isCreatingGroup) return

        onlineGroupName = ""
        onlineGroupError = null
        onlineDialogOpen = true
    }

    fun closeOnlineGroupDialog() {

        if (isCreatingGroup) return

        onlineDialogOpen = false
        onlineGroupName = ""
        onlineGroupError = null
    }

    fun onOnlineGroupName(value: String) {
        onlineGroupName = value
        onlineGroupError = null
    }

    fun createOnlineGroup() {
        if (isCreatingGroup || !onlineDialogOpen) return

        val name = onlineGroupName.trim()

        if (name.isBlank()) {
            onlineGroupError = "Vui lòng nhập tên nhóm"
            return
        }

        if (name.length > 100) {
            onlineGroupError = "Tên nhóm tối đa 100 ký tự"
            return
        }

        isCreatingGroup = true
        onlineGroupError = null

        viewModelScope.launch {

            try {

                val error = sharedGroups.createGroup(name)

                if (error == null) {

                    onlineDialogOpen = false
                    onlineGroupName = ""

                } else {

                    onlineGroupError = error
                }

            } finally {

                isCreatingGroup = false
            }
        }
    }
}

class GroupDetailViewModel(
    private val finance: FinanceRepository,
    private val groupId: String
) : ViewModel() {
    val data = finance.data

    var paymentError by mutableStateOf<String?>(null)
        private set

    fun clearPaymentError() {
        paymentError = null
    }

    fun markPaid(
        displayedGroup: Group,
        transfer: Transfer
    ): Boolean {

        paymentError = null

        return try {

            finance.update { current ->

                val group = requireNotNull(
                    current.group(groupId)
                ) {
                    "Nhóm không tồn tại"
                }

                require(group == displayedGroup) {
                    "Công nợ đã thay đổi, vui lòng kiểm tra lại"
                }

                require(group.dataError() == null) {
                    "Dữ liệu nhóm không hợp lệ"
                }

                require(transfer in group.suggestions()) {
                    "Khoản thanh toán không còn hợp lệ"
                }

                current.markPaid(
                    groupId,
                    transfer
                )
            }

            true

        } catch (e: IllegalArgumentException) {

            paymentError = e.message
                ?: "Không thể xác nhận thanh toán"

            false
        }
    }
}

class AddGroupExpenseViewModel(
    private val finance: FinanceRepository,
    private val groupId: String
) : ViewModel() {
    val group: Group? = finance.data.value.group(groupId)

    var title by mutableStateOf("")

    var amount by mutableStateOf("")
        private set

    var paidBy by mutableStateOf(Catalog.ME)

    var selected by mutableStateOf(
        group?.members.orEmpty().map { it.id }
    )
        private set

    var saveError by mutableStateOf<String?>(null)
        private set

    private var tried by mutableStateOf(false)

    private var saved = false

    val amountValue: Long
        get() = if (
            amount.length <= 12 &&
            amount.all { it in '0'..'9' }
        ) {
            amount.toLongOrNull() ?: 0L
        } else {
            0L
        }

    val titleError: String?
        get() = if (tried && title.isBlank()) {
            "Vui lòng nhập nội dung"
        } else {
            null
        }

    val amountError: String?
        get() = when {

            !tried -> null

            amount.isBlank() ->
                "Vui lòng nhập số tiền"

            amount.any { it !in '0'..'9' } ->
                "Số tiền chỉ được chứa chữ số"

            amount.length > 12 ->
                "Số tiền tối đa 12 chữ số"

            amountValue <= 0L ->
                "Số tiền phải lớn hơn 0"

            else -> null
        }

    val selectionError: Boolean
        get() = tried && selected.isEmpty()

    fun onAmount(value: String) {
        amount = value
        saveError = null
    }

    fun toggle(memberId: String) {

        if (group?.members?.none {
                it.id == memberId
            } != false
        ) return

        selected = if (memberId in selected) {
            selected - memberId
        } else {
            selected + memberId
        }

        saveError = null
    }

    fun save(): Boolean {

        if (saved) return false

        tried = true
        saveError = null

        if (
            titleError != null ||
            amountError != null ||
            selectionError
        ) {
            return false
        }

        val expense = GroupExpense(
            id = System.nanoTime(),
            title = title.trim(),
            paidBy = paidBy,
            amount = amountValue,
            participants = selected.toList()
        )

        return try {

            finance.update { current ->
                current.addGroupExpense(
                    groupId,
                    expense
                )
            }

            saved = true

            true

        } catch (e: IllegalArgumentException) {

            saveError = e.message
                ?: "Không thể lưu khoản chi"

            false
        }
    }
}

class AddGroupViewModel(
    private val finance: FinanceRepository,
    private val auth: AuthRepository
) : ViewModel() {
    var name by mutableStateOf("")
        private set

    var members by mutableStateOf("")
        private set

    var nameError by mutableStateOf<String?>(null)
        private set

    var saveError by mutableStateOf<String?>(null)
        private set

    private var saved = false

    // Tên người dùng đang đăng nhập
    val ownerName: String
        get() = auth.session.value
            ?.name
            ?.trim()
            .orEmpty()

    // Cập nhật tên nhóm
    fun onName(value: String) {
        name = value
        nameError = null
        saveError = null
    }

    // Cập nhật danh sách thành viên
    fun onMembers(value: String) {
        members = value
        saveError = null
    }

    // Tách chuỗi thành danh sách thành viên
    fun parseMembers(): List<String> {

        return members
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    // Lưu nhóm
    fun save(): Boolean {

        if (saved) return false

        nameError = null
        saveError = null

        val session = auth.session.value

        if (session == null) {
            saveError = "Vui lòng đăng nhập lại"
            return false
        }

        if (name.isBlank()) {
            nameError = "Vui lòng nhập tên nhóm"
            return false
        }

        val creatorName = session.name.trim()

        if (creatorName.isBlank()) {
            saveError = "Không tìm thấy tên người dùng"
            return false
        }

        val groupId = UUID.randomUUID().toString()

        val groupName = name.trim()

        val memberNames = parseMembers()

        return try {

            finance.update { current ->

                current.createLocalGroup(
                    groupId = groupId,
                    groupName = groupName,
                    ownerName = creatorName,
                    memberNames = memberNames
                )
            }

            if (finance.data.value.group(groupId) == null) {
                saveError = "Chưa thể lưu nhóm, vui lòng thử lại"
                return false
            }

            saved = true

            true

        } catch (e: IllegalArgumentException) {

            saveError = e.message
                ?: "Không thể tạo nhóm"

            false
        }
    }
}

class JoinGroupViewModel : ViewModel() {
    var code by mutableStateOf("")
        private set

    var codeError by mutableStateOf<String?>(null)
        private set

    fun onCode(value: String) {
        code = value.trim().uppercase()
        codeError = null
    }

    fun validateCode(): Boolean {
        codeError = when {

            code.isBlank() ->
                "Vui lòng nhập mã mời"

            code.length != 6 ->
                "Mã mời phải gồm 6 ký tự"

            !code.matches(Regex("[A-Z0-9]{6}")) ->
                "Mã mời chỉ chứa chữ cái và chữ số"

            else -> null
        }

        return codeError == null
    }

    fun join(): Boolean {
        if (!validateCode()) return false

        codeError = "Chức năng nhóm trực tuyến đang được phát triển"

        return false
    }
}
