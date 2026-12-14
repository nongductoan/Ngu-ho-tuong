package com.example.myapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapp.data.FinanceRepository
import com.example.myapp.data.TxType
import com.example.myapp.domain.Catalog

class AddTxnViewModel(private val finance: FinanceRepository, initial: TxType) : ViewModel() {
    val data = finance.data
    var type by mutableStateOf(initial)
        private set
    var amount by mutableStateOf("")
        private set
    var categoryId by mutableStateOf(Catalog.categories.first { it.type == initial }.id)
    var walletId by mutableStateOf("cash")
    var toWalletId by mutableStateOf("vcb")
    var note by mutableStateOf("")
    var recurring by mutableStateOf(false)
    private var tried by mutableStateOf(false)

    val categories get() = Catalog.categories.filter { it.type == type }
    private val amountValue get() = amount.toLongOrNull() ?: 0L
    val amountError get() = if (tried && amountValue <= 0) "Số tiền phải lớn hơn 0" else null
    val walletError get() = if (type == TxType.TRANSFER && walletId == toWalletId) "Ví nguồn và ví đích phải khác nhau" else null

    fun onType(value: TxType) {
        type = value
        Catalog.categories.firstOrNull { it.type == value }?.let { categoryId = it.id }
    }

    fun onAmount(value: String) { amount = digits(value) }

    /** Trả về true nếu đã lưu. */
    fun save(): Boolean {
        tried = true
        if (amountValue <= 0 || walletError != null) return false
        val transfer = type == TxType.TRANSFER
        val category = if (transfer) "transfer" else categoryId
        val title = note.ifBlank { if (transfer) "Chuyển ví" else Catalog.category(category).name }
        finance.update { it.addTxn(title, amountValue, type, category, walletId, if (transfer) toWalletId else null) }
        return true
    }
}

class ConfirmOcrViewModel(private val finance: FinanceRepository) : ViewModel() {
    val data = finance.data
    var store by mutableStateOf("Highlands Coffee")
    var amount by mutableStateOf("59000")
        private set
    var categoryId by mutableStateOf("food")
    var walletId by mutableStateOf("momo")
    private var tried by mutableStateOf(false)

    private val amountValue get() = amount.toLongOrNull() ?: 0L
    val storeError get() = if (tried && store.isBlank()) "Vui lòng nhập tên cửa hàng" else null
    val amountError get() = if (tried && amountValue <= 0) "Số tiền phải lớn hơn 0" else null
    val expenseCategories = Catalog.categories.filter { it.type == TxType.EXPENSE }

    fun onAmount(value: String) { amount = digits(value) }

    fun save(): Boolean {
        tried = true
        if (store.isBlank() || amountValue <= 0) return false
        finance.update { it.addTxn(store, amountValue, TxType.EXPENSE, categoryId, walletId) }
        return true
    }
}
