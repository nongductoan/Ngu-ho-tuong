package com.example.myapp

import com.example.myapp.data.SampleData
import com.example.myapp.data.toDb
import com.example.myapp.data.toModel
import org.junit.Assert.assertEquals
import org.junit.Test

class GoalTest {

    private val data = SampleData

    @Test
    fun depositSuccessfully() {

        val result = data.deposit(
            0,
            "cash",
            500_000
        )

        assertEquals(
            data.goals[0].saved + 500_000,
            result.goals[0].saved
        )

        assertEquals(
            data.totalBalance - 500_000,
            result.totalBalance
        )
    }

    @Test
    fun depositDeductsCorrectWallet() {

        val result = data.deposit(
            0,
            "vcb",
            1_000_000
        )

        val oldWallet = data.wallets.first {
            it.id == "vcb"
        }

        val newWallet = result.wallets.first {
            it.id == "vcb"
        }

        assertEquals(
            oldWallet.balance - 1_000_000,
            newWallet.balance
        )

        assertEquals(
            data.wallets.filter { it.id != "vcb" },
            result.wallets.filter { it.id != "vcb" }
        )
    }

    @Test
    fun depositKeepsTotalAssets() {

        val result = data.deposit(
            0,
            "cash",
            500_000
        )

        assertEquals(
            data.totalAssets,
            result.totalAssets
        )
    }

    @Test
    fun depositDoesNotChangeReports() {

        val result = data.deposit(
            0,
            "cash",
            500_000
        )

        assertEquals(data.txns, result.txns)

        assertEquals(
            data.totalExpense,
            result.totalExpense
        )

        assertEquals(
            data.totalIncome,
            result.totalIncome
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectZeroDeposit() {
        data.deposit(0, "cash", 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectNegativeDeposit() {
        data.deposit(0, "cash", -100_000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectInsufficientBalance() {
        data.deposit(0, "cash", 3_000_000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectUnknownWallet() {
        data.deposit(0, "unknown", 100_000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectUnknownGoal() {
        data.deposit(99, "cash", 100_000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectDepositExceedingTarget() {

        val goal = data.goals[0]

        val remaining = goal.target - goal.saved

        data.deposit(
            0,
            "vcb",
            remaining + 1
        )
    }

    @Test
    fun completeGoalSuccessfully() {

        val goal = data.goals[0]

        val remaining = goal.target - goal.saved

        val result = data.deposit(
            0,
            "vcb",
            remaining
        )

        assertEquals(
            goal.target,
            result.goals[0].saved
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectDepositIntoCompletedGoal() {

        val goal = data.goals[0]

        val remaining = goal.target - goal.saved

        val completed = data.deposit(
            0,
            "vcb",
            remaining
        )

        completed.deposit(
            0,
            "cash",
            100_000
        )
    }

    @Test
    fun depositKeepsOtherGoalsUnchanged() {

        val result = data.deposit(
            0,
            "cash",
            100_000
        )

        assertEquals(
            data.goals[1],
            result.goals[1]
        )
    }

    @Test
    fun databaseMappingKeepsDeposit() {

        val updated = data.deposit(
            0,
            "cash",
            500_000
        )

        val restored = updated.toDb().toModel()

        assertEquals(updated.wallets, restored.wallets)
        assertEquals(updated.goals, restored.goals)
        assertEquals(updated.totalAssets, restored.totalAssets)
    }
}