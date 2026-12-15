package com.example.myapp

import com.example.myapp.data.Group
import com.example.myapp.data.GroupExpense
import com.example.myapp.data.Member
import com.example.myapp.data.Transfer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.example.myapp.domain.FinanceData
import com.example.myapp.domain.Catalog
import com.example.myapp.data.toDb
import com.example.myapp.data.toModel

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

    private fun createFinanceData(): FinanceData {
        val updated = group.copy(
            expenses = listOf(
                createExpense(300_000)
            )
        )

        return FinanceData(
            groups = listOf(updated)
        )
    }

    @Test
    fun addGroupExpenseSuccessfully() {
        val data = FinanceData(
            groups = listOf(group)
        )

        val result = data.addGroupExpense(
            "g1",
            createExpense(300_000)
        )

        assertEquals(
            1,
            result.group("g1")!!.expenses.size
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectUnknownGroupExpense() {
        val data = createFinanceData()

        data.addGroupExpense(
            "unknown",
            createExpense(100_000)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectDuplicateExpenseId() {
        val data = createFinanceData()

        data.addGroupExpense(
            "g1",
            createExpense(100_000)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectInvalidPayer() {
        val data = FinanceData(
            groups = listOf(group)
        )

        data.addGroupExpense(
            "g1",
            createExpense(
                100_000,
                paidBy = "unknown"
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectBlankExpenseTitle() {
        val data = FinanceData(
            groups = listOf(group)
        )

        data.addGroupExpense(
            "g1",
            createExpense(100_000).copy(
                title = "   "
            )
        )
    }

    @Test
    fun markPaidSuccessfully() {
        val data = createFinanceData()

        val result = data.markPaid(
            "g1",
            Transfer("m2", "m1", 100_000)
        )

        val balances = result.group("g1")!!.balances()

        assertEquals(0L, balances.getValue("m2"))
        assertEquals(100_000L, balances.getValue("m1"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectDuplicatePayment() {
        val data = createFinanceData()

        val transfer = Transfer(
            "m2",
            "m1",
            100_000
        )

        val paid = data.markPaid("g1", transfer)

        paid.markPaid("g1", transfer)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectOverpayment() {
        createFinanceData().markPaid(
            "g1",
            Transfer("m2", "m1", 150_000)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectSelfPayment() {
        createFinanceData().markPaid(
            "g1",
            Transfer("m2", "m2", 50_000)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectReversePayment() {
        createFinanceData().markPaid(
            "g1",
            Transfer("m1", "m2", 50_000)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectUnknownPaymentMember() {
        createFinanceData().markPaid(
            "g1",
            Transfer("unknown", "m1", 50_000)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectZeroPayment() {
        createFinanceData().markPaid(
            "g1",
            Transfer("m2", "m1", 0)
        )
    }

    @Test
    fun partialPaymentKeepsRemainingDebt() {
        val result = createFinanceData().markPaid(
            "g1",
            Transfer("m2", "m1", 40_000)
        )

        val balances = result.group("g1")!!.balances()

        assertEquals(-60_000L, balances.getValue("m2"))
        assertEquals(160_000L, balances.getValue("m1"))
        assertEquals(0L, balances.values.sum())
    }

    @Test
    fun detectInvalidGroupData() {
        val invalidGroup = group.copy(
            expenses = listOf(
                createExpense(
                    100_000,
                    selected = emptyList()
                )
            )
        )

        assertTrue(invalidGroup.dataError() != null)
    }

    @Test
    fun createLocalGroupSuccessfully() {
        val data = FinanceData()

        val result = data.createLocalGroup(
            groupId = "g1",
            groupName = "Đi du lịch",
            ownerName = "Nguyễn Văn A",
            memberNames = listOf("Bình", "Chi")
        )

        val created = result.groups.single()

        assertEquals("Đi du lịch", created.name)
        assertEquals(3, created.members.size)

        assertEquals(
            "Nguyễn Văn A",
            created.memberName(Catalog.ME)
        )

        assertTrue(created.expenses.isEmpty())
        assertTrue(created.paid.isEmpty())
    }

    @Test
    fun createGroupTrimsNames() {
        val result = FinanceData().createLocalGroup(
            groupId = "g1",
            groupName = "  Đi Sapa  ",
            ownerName = "  Nguyễn Văn A  ",
            memberNames = listOf(
                " Bình ",
                " Chi ",
                "",
                "   "
            )
        )

        val created = result.groups.single()

        assertEquals("Đi Sapa", created.name)
        assertEquals(3, created.members.size)

        assertEquals(
            listOf("Nguyễn Văn A", "Bình", "Chi"),
            created.members.map { it.name }
        )
    }

    @Test
    fun groupMemberIdsAreUnique() {
        val result = FinanceData().createLocalGroup(
            "g1",
            "Nhóm bạn",
            "An",
            listOf("Bình", "Bình", "Chi")
        )

        val ids = result.groups
            .single()
            .members
            .map { it.id }

        assertEquals(ids.size, ids.toSet().size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectBlankGroupName() {
        FinanceData().createLocalGroup(
            "g1",
            "    ",
            "An",
            listOf("Bình")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectBlankGroupOwner() {
        FinanceData().createLocalGroup(
            "g1",
            "Đi chơi",
            "",
            listOf("Bình")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectDuplicateGroupId() {
        val data = FinanceData(
            groups = listOf(group)
        )

        data.createLocalGroup(
            "g1",
            "Nhóm mới",
            "An",
            listOf("Bình")
        )
    }

    @Test
    fun newGroupHasZeroBalances() {

        val result = FinanceData().createLocalGroup(
            "g1",
            "Đi chơi",
            "An",
            listOf("Bình", "Chi")
        )

        val created = result.groups.single()

        assertEquals(0L, created.total)

        assertTrue(
            created.balances().values.all {
                it == 0L
            }
        )

        assertTrue(created.suggestions().isEmpty())
    }

    @Test
    fun databaseMappingKeepsCreatedGroup() {
        val updated = FinanceData().createLocalGroup(
            "g1",
            "Đi chơi",
            "An",
            listOf("Bình", "Chi")
        )

        val restored = updated.toDb().toModel()

        assertEquals(
            updated.groups,
            restored.groups
        )
    }

}