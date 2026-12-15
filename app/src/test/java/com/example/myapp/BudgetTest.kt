package com.example.myapp

import com.example.myapp.data.SampleData
import com.example.myapp.data.toDb
import com.example.myapp.data.toModel
import com.example.myapp.domain.BudgetLevel
import com.example.myapp.domain.BudgetStatus
import com.example.myapp.domain.Catalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetTest {

    private val data = SampleData

    @Test
    fun addBudgetSuccessfully() {

        val result = data.addBudget(
            "health",
            1000000
        )

        assertEquals(
            data.budgets.size + 1,
            result.budgets.size
        )

        assertTrue(
            result.budgets.any {
                it.categoryId == "health"
            }
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectZeroBudget() {

        data.addBudget("health", 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectNegativeBudget() {

        data.addBudget("health", -100000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectDuplicateBudget() {

        data.addBudget("food", 5000000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectIncomeCategory() {

        data.addBudget("salary", 1000000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectUnknownCategory() {

        data.addBudget("unknown", 1000000)
    }

    @Test
    fun updateBudgetSuccessfully() {

        val result = data.updateBudget(
            "food",
            5000000
        )

        val budget = result.budgets.first {
            it.categoryId == "food"
        }

        assertEquals(
            5000000L,
            budget.limit
        )

        assertEquals(
            data.budgets.size,
            result.budgets.size
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectInvalidUpdatedLimit() {

        data.updateBudget("food", 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectMissingBudgetUpdate() {

        data.updateBudget("unknown", 1000000)
    }

    @Test
    fun deleteBudgetSuccessfully() {

        val result = data.deleteBudget("food")

        assertTrue(
            result.budgets.none {
                it.categoryId == "food"
            }
        )

        assertEquals(
            data.budgets.size - 1,
            result.budgets.size
        )
    }

    @Test
    fun deleteBudgetKeepsTransactions() {

        val result = data.deleteBudget("food")

        assertEquals(data.txns, result.txns)

        assertEquals(
            data.totalBalance,
            result.totalBalance
        )
    }

    @Test
    fun normalBudgetStatus() {

        val status = BudgetStatus(
            Catalog.category("food"),
            1000000,
            300000
        )

        assertEquals(
            BudgetLevel.NORMAL,
            status.level
        )

        assertEquals(700000L, status.remaining)
        assertEquals(30, status.percentage)
    }

    @Test
    fun warningBudgetStatus() {

        val status = BudgetStatus(
            Catalog.category("food"),
            1000000,
            800000
        )

        assertEquals(
            BudgetLevel.WARNING,
            status.level
        )

        assertEquals(80, status.percentage)
    }

    @Test
    fun reachedBudgetStatus() {

        val status = BudgetStatus(
            Catalog.category("food"),
            1000000,
            1000000
        )

        assertEquals(
            BudgetLevel.REACHED,
            status.level
        )

        assertEquals(0L, status.remaining)
        assertEquals(0L, status.exceededAmount)
    }

    @Test
    fun exceededBudgetStatus() {

        val status = BudgetStatus(
            Catalog.category("food"),
            1000000,
            1200000
        )

        assertEquals(
            BudgetLevel.EXCEEDED,
            status.level
        )

        assertEquals(200000L, status.exceededAmount)
        assertEquals(0L, status.remaining)
        assertEquals(120, status.percentage)
    }

    @Test
    fun budgetResetsUsedAmountNextMonth() {

        val january = data.forMonth(20270101)

        val statuses = january.budgetStatuses()

        assertTrue(
            statuses.all { it.used == 0L }
        )

        assertEquals(
            data.budgets.size,
            statuses.size
        )
    }

    @Test
    fun databaseMappingKeepsBudgetChanges() {

        val updated = data
            .updateBudget("food", 5000000)
            .deleteBudget("shopping")
            .addBudget("health", 1000000)

        val restored = updated.toDb().toModel()

        assertEquals(
            updated.budgets,
            restored.budgets
        )
    }

    @Test
    fun budgetPercentageIsAccurate() {
        val status = BudgetStatus(
            Catalog.category("food"),
            1_000_000,
            290_000
        )

        assertEquals(29, status.percentage)
    }
}