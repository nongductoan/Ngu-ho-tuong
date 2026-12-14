package com.example.myapp

import com.example.myapp.data.SampleData
import com.example.myapp.data.TxType
import com.example.myapp.data.toDb
import com.example.myapp.data.toModel
import com.example.myapp.domain.FinanceData
import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceDataTest {
    private val data = SampleData
    private fun FinanceData.balance(id: String) = wallets.first { it.id == id }.balance

    @Test fun totalBalanceOfSample() = assertEquals(18_450_000L, data.totalBalance)

    @Test fun expenseReducesWalletAndCanBeUndone() {
        val after = data.addTxn("Phở", 50_000, TxType.EXPENSE, "food", "cash")
        assertEquals(data.balance("cash") - 50_000, after.balance("cash"))
        assertEquals(data.spent("food") + 50_000, after.spent("food"))
        assertEquals(data, after.deleteTxn(after.txns.first()))
    }

    @Test fun transferMovesMoneyWithoutChangingTotal() {
        val after = data.addTxn("Chuyển ví", 100_000, TxType.TRANSFER, "transfer", "vcb", "cash")
        assertEquals(data.totalBalance, after.totalBalance)
        assertEquals(data.balance("cash") + 100_000, after.balance("cash"))
        assertEquals(data, after.deleteTxn(after.txns.first()))
    }

    @Test fun idsStayUnique() {
        val after = data.addWallet("A", 0).addTxn("x", 1, TxType.INCOME, "gift", "cash").addWallet("B", 0)
        assertEquals(after.wallets.size, after.wallets.map { it.id }.toSet().size)
        assertEquals(after.txns.size, after.txns.map { it.id }.toSet().size)
    }

    @Test fun groupSuggestionsSettleAllDebts() {
        var d = data
        val group = d.group("dalat")!!
        for (t in group.suggestions()) d = d.markPaid("dalat", t)
        assertEquals(listOf(0L, 0L, 0L), d.group("dalat")!!.balances().values.toList())
    }

    @Test fun databaseMappingRoundTrips() = assertEquals(data, data.toDb().toModel())
}
