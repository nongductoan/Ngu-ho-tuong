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
import com.example.myapp.domain.DateRange
import com.example.myapp.domain.ReportDateUtils
import com.example.myapp.domain.ReportPeriod
import com.example.myapp.domain.ExpenseAnalytics
import com.example.myapp.domain.ExpenseComparison
import com.example.myapp.domain.MonthlyExpense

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

class ReportViewModel(
    finance: FinanceRepository
) : ViewModel() {

    // Dữ liệu tài chính gốc
    val data = finance.data

    // Mặc định xem báo cáo tháng
    var period by mutableStateOf(ReportPeriod.MONTH)
        private set

    // Độ lệch so với kỳ hiện tại
    var offset by mutableIntStateOf(0)
        private set

    // Danh sách các loại báo cáo
    val periods = ReportPeriod.entries

    // Chọn loại báo cáo
    fun selectPeriod(index: Int) {

        val selected = periods.getOrNull(index)
            ?: return

        period = selected

        offset = 0
    }

    // Quay về kỳ trước
    fun previousPeriod() {
        offset--
    }

    // Chuyển sang kỳ sau
    fun nextPeriod() {
        if (offset < 0) {
            offset++
        }
    }

    // Quay về kỳ hiện tại
    fun resetPeriod() {
        offset = 0
    }

    // Kiểm tra có thể chuyển sang kỳ sau không
    val canGoNext: Boolean
        get() = offset < 0

    // Lấy khoảng ngày của kỳ đang chọn
    fun getRange(today: Int): DateRange {
        return ReportDateUtils.getRange(
            period = period,
            date = today,
            offset = offset
        )
    }

    // Lấy tiêu đề báo cáo
    fun getTitle(range: DateRange): String {
        return ReportDateUtils.getTitle(
            period = period,
            range = range
        )
    }

    // Lọc dữ liệu báo cáo
    fun getReportData(
        source: FinanceData,
        range: DateRange
    ): FinanceData {
        return source.forRange(range)
    }

    // Lấy dữ liệu biểu đồ 6 tháng
    fun getMonthlyExpenses(
        source: FinanceData,
        today: Int
    ): List<MonthlyExpense> {

        val range = getRange(today)

        val endDate = minOf(
            range.endDate,
            today
        )

        return ExpenseAnalytics.lastSixMonths(
            data = source,
            endDate = endDate
        )
    }

    // So sánh với kỳ trước
    fun getExpenseComparison(
        source: FinanceData,
        today: Int
    ): ExpenseComparison {

        return ExpenseAnalytics.compareExpenses(
            data = source,
            period = period,
            date = today,
            offset = offset
        )
    }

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
    private val finance: FinanceRepository,
    private val auth: AuthRepository,
    private val settingsRepo: SettingsRepository,
) : ViewModel() {
    val data = finance.data
    val settings = settingsRepo.settings
    val name get() = auth.session.value?.name.orEmpty()
    val email get() = auth.session.value?.email.orEmpty()

    var categoryError by mutableStateOf<String?>(null)
        private set

    fun clearCategoryError() {
        categoryError = null
    }

    fun addCategory(name: String, type: TxType, iconKey: String, colorHex: Long): Boolean {
        return try {
            categoryError = null
            finance.update { it.addCategory(name, type, iconKey, colorHex) }
            true
        } catch (e: IllegalArgumentException) {
            categoryError = e.message
            false
        }
    }

    fun updateCategory(id: String, name: String, iconKey: String, colorHex: Long): Boolean {
        return try {
            categoryError = null
            finance.update { it.updateCategory(id, name, iconKey, colorHex) }
            true
        } catch (e: IllegalArgumentException) {
            categoryError = e.message
            false
        }
    }

    fun deleteCategory(id: String): Boolean {
        return try {
            categoryError = null
            finance.update { it.deleteCategory(id) }
            true
        } catch (e: IllegalArgumentException) {
            categoryError = e.message
            false
        }
    }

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
