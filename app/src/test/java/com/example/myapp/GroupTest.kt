package com.example.myapp

import com.example.myapp.data.Group
import com.example.myapp.data.GroupExpense
import com.example.myapp.data.Member
import com.example.myapp.data.Transfer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupTest {
    private val group = Group(
        id = "g1",
        name = "Đi du lịch",
        members = listOf(
            Member("m1", "An"),
            Member("m2", "Bình"),
            Member("m3", "Chi")
        )
    )

    private val participants = listOf(
        "m1", "m2", "m3"
    )

    private fun createExpense(
        amount: Long,
        paidBy: String = "m1",
        selected: List<String> = participants
    ): GroupExpense {

        return GroupExpense(
            id = 1L,
            title = "Ăn trưa",
            paidBy = paidBy,
            amount = amount,
            participants = selected
        )
    }

    @Test
    fun splitEvenly() {
        val result = group.splitAmount(
            300_000,
            participants
        )

        assertEquals(100_000L, result.getValue("m1"))
        assertEquals(100_000L, result.getValue("m2"))
        assertEquals(100_000L, result.getValue("m3"))
    }

    @Test
    fun splitWithRemainder() {
        val result = group.splitAmount(
            100_000,
            participants
        )

        assertEquals(33_334L, result.getValue("m1"))
        assertEquals(33_333L, result.getValue("m2"))
        assertEquals(33_333L, result.getValue("m3"))

        assertEquals(100_000L, result.values.sum())
    }

    @Test
    fun splitTwoRemainingDong() {
        val result = group.splitAmount(
            100_001,
            participants
        )

        assertEquals(33_334L, result.getValue("m1"))
        assertEquals(33_334L, result.getValue("m2"))
        assertEquals(33_333L, result.getValue("m3"))
    }

    @Test
    fun splitKeepsOriginalAmount() {
        for (amount in 1L..10_000L) {

            val shares = group.splitAmount(
                amount,
                participants
            )

            assertEquals(
                amount,
                shares.values.sum()
            )
        }
    }

    @Test
    fun splitIsIndependentOfSelectionOrder() {
        val first = group.splitAmount(
            100_000,
            listOf("m1", "m2", "m3")
        )

        val second = group.splitAmount(
            100_000,
            listOf("m3", "m1", "m2")
        )

        assertEquals(first, second)
    }

    @Test
    fun splitOnlySelectedMembers() {
        val result = group.splitAmount(
            100_000,
            listOf("m1", "m3")
        )

        assertEquals(2, result.size)
        assertEquals(50_000L, result.getValue("m1"))
        assertEquals(50_000L, result.getValue("m3"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectEmptyParticipants() {
        group.splitAmount(100_000, emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectDuplicateParticipants() {
        group.splitAmount(
            100_000,
            listOf("m1", "m1", "m2")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectUnknownMember() {
        group.splitAmount(
            100_000,
            listOf("m1", "unknown")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectNegativeAmount() {
        group.splitAmount(-100_000, participants)
    }

    @Test
    fun balancesAlwaysSumToZero() {
        val updated = group.copy(
            expenses = listOf(
                createExpense(100_000)
            )
        )

        val balances = updated.balances()

        assertEquals(0L, balances.values.sum())

        assertEquals(
            66_666L,
            balances.getValue("m1")
        )

        assertEquals(
            -33_333L,
            balances.getValue("m2")
        )

        assertEquals(
            -33_333L,
            balances.getValue("m3")
        )
    }

    @Test
    fun payerDoesNotParticipate() {
        val updated = group.copy(
            expenses = listOf(
                createExpense(
                    amount = 200_000,
                    paidBy = "m1",
                    selected = listOf("m2", "m3")
                )
            )
        )

        val balances = updated.balances()

        assertEquals(200_000L, balances.getValue("m1"))
        assertEquals(-100_000L, balances.getValue("m2"))
        assertEquals(-100_000L, balances.getValue("m3"))

        assertEquals(0L, updated.shareOf("m1"))
    }

    @Test
    fun calculateActualMemberShare() {
        val updated = group.copy(
            expenses = listOf(
                createExpense(300_000),

                createExpense(
                    amount = 200_000,
                    selected = listOf("m1", "m2")
                ).copy(id = 2L)
            )
        )

        assertEquals(200_000L, updated.shareOf("m1"))
        assertEquals(200_000L, updated.shareOf("m2"))
        assertEquals(100_000L, updated.shareOf("m3"))
    }

    @Test
    fun suggestionsSettleRemainderCorrectly() {
        val updated = group.copy(
            expenses = listOf(
                createExpense(100_000)
            )
        )

        val suggestions = updated.suggestions()

        val settled = updated.copy(
            paid = suggestions
        )

        assertTrue(
            settled.balances().values.all {
                it == 0L
            }
        )

        assertTrue(settled.suggestions().isEmpty())
    }

    @Test
    fun partialPaymentUpdatesBalances() {
        val updated = group.copy(
            expenses = listOf(
                createExpense(300_000)
            ),

            paid = listOf(
                Transfer("m2", "m1", 50_000)
            )
        )

        val balances = updated.balances()

        assertEquals(150_000L, balances.getValue("m1"))
        assertEquals(-50_000L, balances.getValue("m2"))
        assertEquals(-100_000L, balances.getValue("m3"))

        assertEquals(0L, balances.values.sum())
    }
}