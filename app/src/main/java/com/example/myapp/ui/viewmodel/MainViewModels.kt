package com.example.myapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.AuthRepository
import com.example.myapp.data.FinanceRepository
import com.example.myapp.data.SettingsRepository
import com.example.myapp.data.TxType
import com.example.myapp.data.Txn
import com.example.myapp.domain.Catalog
import com.example.myapp.domain.FinanceData
import kotlinx.coroutines.launch

class OverviewViewModel(
    finance: FinanceRepository,
    private val auth: AuthRepository,
    private val settingsRepo: SettingsRepository,
) : ViewModel() {
    val data = finance.data
    val settings = settingsRepo.settings
    val userName get() = auth.session.value?.name.orEmpty()
    val firstName get() = auth.session.value?.firstName ?: "bạn"

    fun toggleHideBalance() = settingsRepo.update { it.copy(hideBalance = !it.hideBalance) }
}

class ReportViewModel(finance: FinanceRepository) : ViewModel() {
    val data = finance.data
    var period by mutableIntStateOf(1)
}

class TransactionsViewModel(private val finance: FinanceRepository) : ViewModel() {
    val data = finance.data
    var filter by mutableIntStateOf(0) // 0 tất cả, 1 chi, 2 thu, 3 chuyển ví
    var query by mutableStateOf("")
    var toDelete by mutableStateOf<Txn?>(null)

    fun visible(d: FinanceData): List<Txn> {
        val type = listOf(null, TxType.EXPENSE, TxType.INCOME, TxType.TRANSFER)[filter]
        return d.recentFirst
            .filter { type == null || it.type == type }
            .filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
    }

    fun confirmDelete() {
        toDelete?.let { t -> finance.update { it.deleteTxn(t) } }
        toDelete = null
    }
}

class AccountViewModel(
    finance: FinanceRepository,
    private val auth: AuthRepository,
    private val settingsRepo: SettingsRepository,
) : ViewModel() {
    val data = finance.data
    val settings = settingsRepo.settings
    val name get() = auth.session.value?.name.orEmpty()
    val email get() = auth.session.value?.email.orEmpty()
    val categoryCount = Catalog.categories.size

    var loggingOut by mutableStateOf(false)
        private set

    var logoutError by mutableStateOf<String?>(null)
        private set

    fun setDarkMode(on: Boolean) = settingsRepo.update { it.copy(darkMode = on) }

    fun logout(onDone: () -> Unit) {
        if (loggingOut) return

        loggingOut = true
        logoutError = null

        viewModelScope.launch {
            try {
                auth.logout()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                logoutError = "Không thể hoàn tất đăng xuất. Hãy kiểm tra dung lượng máy và thử lại."
                return@launch
            } finally {
                loggingOut = false
            }

            onDone()
        }
    }
}
