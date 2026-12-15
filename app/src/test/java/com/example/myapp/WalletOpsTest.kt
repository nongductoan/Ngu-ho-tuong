package com.example.myapp

import com.example.myapp.data.SampleData
import com.example.myapp.data.TxType
import org.junit.Assert.assertEquals
import org.junit.Test

class WalletOpsTest {
    private val data = SampleData

    @Test fun renameKeepsBalance() {
        val d = data.renameWallet("momo", "Ví MoMo")
        assertEquals("Ví MoMo", d.wallets.first { it.id == "momo" }.name)
        assertEquals(data.totalBalance, d.totalBalance)
    }

    @Test fun walletWithTransactionsIsNotDeleted() {
        assertEquals(data, data.deleteWallet("cash"))
    }

    @Test fun newEmptyWalletCanBeDeleted() {
        val added = data.addWallet("ZaloPay", 0, "wallet")
        val id = added.wallets.last().id
        assertEquals(data.wallets.size, added.deleteWallet(id).wallets.size)
    }

    @Test fun topUpFromAnotherWalletKeepsTotal() {
        val d = data.addTxn("Nạp MoMo", 300_000, TxType.TRANSFER, "transfer", "vcb", "momo")
        assertEquals(data.totalBalance, d.totalBalance)
        assertEquals(data.wallets.first { it.id == "momo" }.balance + 300_000, d.wallets.first { it.id == "momo" }.balance)
    }
}
