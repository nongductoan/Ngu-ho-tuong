package com.example.myapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapp.data.FinanceRepository
import com.example.myapp.data.Group
import com.example.myapp.data.GroupExpense
import com.example.myapp.data.Member
import com.example.myapp.data.Transfer
import com.example.myapp.domain.Catalog

class GroupsViewModel(finance: FinanceRepository) : ViewModel() {
    val data = finance.data
}

class GroupDetailViewModel(private val finance: FinanceRepository, private val groupId: String) : ViewModel() {
    val data = finance.data
    fun markPaid(transfer: Transfer) = finance.update { it.markPaid(groupId, transfer) }
}

class AddGroupExpenseViewModel(private val finance: FinanceRepository, private val groupId: String) : ViewModel() {
    val group: Group? = finance.data.value.group(groupId)
    var title by mutableStateOf("")
    var amount by mutableStateOf("")
        private set
    var paidBy by mutableStateOf(Catalog.ME)
    var selected by mutableStateOf(group?.members.orEmpty().map { it.id })
        private set
    private var tried by mutableStateOf(false)

    val amountValue get() = amount.toLongOrNull() ?: 0L
    val titleError get() = if (tried && title.isBlank()) "Vui lòng nhập nội dung" else null
    val amountError get() = if (tried && amountValue <= 0) "Số tiền phải lớn hơn 0" else null
    val selectionError get() = tried && selected.isEmpty()

    fun onAmount(value: String) { amount = digits(value) }
    fun toggle(memberId: String) { selected = if (memberId in selected) selected - memberId else selected + memberId }

    fun save(): Boolean {
        tried = true
        if (title.isBlank() || amountValue <= 0 || selected.isEmpty()) return false
        finance.update { it.addGroupExpense(groupId, GroupExpense(System.nanoTime(), title.trim(), paidBy, amountValue, selected)) }
        return true
    }
}

class AddGroupViewModel(private val finance: FinanceRepository) : ViewModel() {
    var name by mutableStateOf("")
    var members by mutableStateOf("")
    private var tried by mutableStateOf(false)
    val nameError get() = if (tried && name.isBlank()) "Vui lòng nhập tên nhóm" else null

    fun save(): Boolean {
        tried = true
        if (name.isBlank()) return false
        val others = members.split(",").map { it.trim() }.filter { it.isNotEmpty() }.mapIndexed { i, n -> Member("n${i + 10}", n) }
        finance.update { it.addGroup(Group("g${it.groups.size + 1}", name.trim(), listOf(Member(Catalog.ME, "An")) + others)) }
        return true
    }
}

class JoinGroupViewModel(private val finance: FinanceRepository) : ViewModel() {
    var code by mutableStateOf("")
        private set
    private var tried by mutableStateOf(false)
    val codeError get() = if (tried && code.length != 6) "Mã mời gồm đúng 6 ký tự" else null

    fun onCode(value: String) { code = value.uppercase().take(6) }

    fun join(): Boolean {
        tried = true
        if (code.length != 6) return false
        finance.update { it.addGroup(Group("j$code", "Nhóm $code", listOf(Member(Catalog.ME, "An"), Member("x1", "Hà")))) }
        return true
    }
}
