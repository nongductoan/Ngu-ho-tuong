package com.example.myapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapp.data.FinanceRepository
import com.example.myapp.data.SettingsRepository
import com.example.myapp.data.TxType
import com.example.myapp.domain.Catalog
import com.example.myapp.domain.FinanceData

class PlanViewModel(private val finance: FinanceRepository) : ViewModel() {
    val data = finance.data
    var segment by mutableIntStateOf(0)

    var addingBudget by mutableStateOf(false)
    var budgetCategory by mutableStateOf("health")
    var budgetLimit by mutableStateOf("")
        private set

    var depositIndex by mutableStateOf<Int?>(null)
        private set
    var depositAmount by mutableStateOf("")
        private set

    fun freeCategories(d: FinanceData) =
        Catalog.categories.filter { it.type == TxType.EXPENSE && d.budgets.none { b -> b.categoryId == it.id } }

    fun onBudgetLimit(value: String) { budgetLimit = digits(value) }

    fun saveBudget() {
        val limit = budgetLimit.toLongOrNull() ?: 0L
        if (limit <= 0 || freeCategories(data.value).none { it.id == budgetCategory }) return
        finance.update { it.addBudget(budgetCategory, limit) }
        budgetLimit = ""
        addingBudget = false
    }

    fun openDeposit(index: Int) { depositAmount = ""; depositIndex = index }
    fun closeDeposit() { depositIndex = null }
    fun onDepositAmount(value: String) { depositAmount = digits(value) }

    fun saveDeposit() {
        val index = depositIndex ?: return
        val value = depositAmount.toLongOrNull() ?: 0L
        if (value <= 0) return
        finance.update { it.deposit(index, value) }
        depositIndex = null
    }
}

class WalletsViewModel(private val finance: FinanceRepository) : ViewModel() {
    val data = finance.data
    var adding by mutableStateOf(false)
    var name by mutableStateOf("")
    var balance by mutableStateOf("")
        private set

    fun onBalance(value: String) { balance = digits(value) }

    fun save() {
        if (name.isBlank()) return
        finance.update { it.addWallet(name.trim(), balance.toLongOrNull() ?: 0L) }
        name = ""; balance = ""; adding = false
    }
}

class CategoriesViewModel(finance: FinanceRepository) : ViewModel() {
    val data = finance.data
    var segment by mutableIntStateOf(0)
    val type get() = if (segment == 0) TxType.EXPENSE else TxType.INCOME
    val categories get() = Catalog.categories.filter { it.type == type }
}

class SecurityViewModel(private val settingsRepo: SettingsRepository) : ViewModel() {
    val settings = settingsRepo.settings

    fun setPin(on: Boolean) = settingsRepo.update { it.copy(pinEnabled = on, biometricEnabled = on && it.biometricEnabled) }

    fun setBiometric(on: Boolean) = settingsRepo.update { if (it.pinEnabled) it.copy(biometricEnabled = on) else it }
}
