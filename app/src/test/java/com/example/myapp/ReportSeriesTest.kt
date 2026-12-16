package com.example.myapp

import com.example.myapp.data.TxType
import com.example.myapp.data.Txn
import com.example.myapp.domain.FinanceData
import com.example.myapp.domain.ReportDateUtils
import com.example.myapp.domain.ReportPeriod
import com.example.myapp.ui.viewmodel.ReportViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportSeriesTest {
    private fun txn(id: Long, day: Int, type: TxType, amount: Long) =
        Txn(id = id, title = "t$id", categoryId = "c", walletId = "w", amount = amount, type = type, day = day)

    // 07/12/2026 là thứ Hai
    private val today = 20261209
    private val data = FinanceData(
        txns = listOf(
            txn(1, 20261207, TxType.EXPENSE, 100),
            txn(2, 20261209, TxType.INCOME, 5_000),
            txn(3, 20261213, TxType.EXPENSE, 40),
            txn(4, 20261101, TxType.EXPENSE, 999),
        ),
    )

    private fun series(period: ReportPeriod) =
        ReportViewModel.buildSeries(data, period, ReportDateUtils.getRange(period, today, 0), today)

    @Test fun weekHasSevenDaysFromMonday() {
        val s = series(ReportPeriod.WEEK)
        assertEquals(listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN"), s.labels)
        assertEquals(5_000L, s.income[2])
        assertEquals(100L, s.expense[0])
        assertEquals(40L, s.expense[6])
        assertEquals(3, s.pastCount) // đến thứ Tư 09/12
    }

    @Test fun monthIsDailyAndExcludesOtherMonths() {
        val s = series(ReportPeriod.MONTH)
        assertEquals(31, s.labels.size)
        assertEquals(140L, s.expense.sum())
        assertEquals(9, s.pastCount)
    }

    @Test fun yearIsMonthlyAndKeepsAllTotals() {
        val s = series(ReportPeriod.YEAR)
        assertEquals(12, s.labels.size)
        assertEquals(1_139L, s.expense.sum())
        assertEquals(999L, s.expense[10])
        assertEquals(12, s.pastCount)
    }
}
