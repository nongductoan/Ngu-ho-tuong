package com.example.myapp.data

import com.example.myapp.domain.Catalog
import com.example.myapp.domain.FinanceData

fun createInitialData(): FinanceData {
    return FinanceData(
        wallets = listOf(
            Wallet(
                id = "cash",
                name = "Tiền mặt",
                balance = 0L,
                iconKey = "cash"
            )
        ),
        txns = emptyList(),
        budgets = emptyList(),
        goals = emptyList(),
        groups = emptyList() ,
        categories = Catalog.categories
    )
}