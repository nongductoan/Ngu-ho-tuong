package com.example.myapp.domain

import com.example.myapp.data.Budget
import com.example.myapp.data.Category
import com.example.myapp.data.Goal
import com.example.myapp.data.Group
import com.example.myapp.data.GroupExpense
import com.example.myapp.data.Transfer
import com.example.myapp.data.TxType
import com.example.myapp.data.Txn
import com.example.myapp.data.Wallet

/** Danh mục và hằng số dùng chung. */
object Catalog {
    const val ME = "m1"
    const val PREV_MONTH_EXPENSE = 7_420_000L

    val categories = listOf(
        Category("food", "Ăn uống", TxType.EXPENSE),
        Category("transport", "Đi lại", TxType.EXPENSE),
        Category("shopping", "Mua sắm", TxType.EXPENSE),
        Category("bills", "Hóa đơn", TxType.EXPENSE),
        Category("health", "Sức khỏe", TxType.EXPENSE),
        Category("edu", "Học tập", TxType.EXPENSE),
        Category("salary", "Lương", TxType.INCOME),
        Category("gift", "Quà tặng", TxType.INCOME),
        Category("transfer", "Chuyển ví", TxType.TRANSFER),
    )

    fun category(id: String) = categories.firstOrNull { it.id == id } ?: categories.first()

    fun dayLabel(day: Int): String {
        return FinanceDate.label(day)
    }
}

data class BudgetStatus(val category: Category, val limit: Long, val used: Long)

/**
 * Toàn bộ dữ liệu tài chính của một người dùng.
 * Mọi thao tác là hàm thuần: trả về bản mới, nên kiểm thử được mà không cần Android.
 */
data class FinanceData(
    val wallets: List<Wallet> = emptyList(),
    val txns: List<Txn> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val groups: List<Group> = emptyList(),
) {
    // ---- Tính toán ----
    val totalBalance: Long get() = wallets.sumOf { it.balance }
    val totalIncome: Long
        get() = txns
            .filter { it.type == TxType.INCOME }
            .sumOf { it.amount }

    val totalExpense: Long
        get() = txns
            .filter { it.type == TxType.EXPENSE }
            .sumOf { it.amount }

    val netIncome: Long
        get() = totalIncome - totalExpense

    // Giữ tương thích với các màn hình hiện tại
    val monthIncome: Long
        get() = totalIncome

    val monthExpense: Long
        get() = totalExpense
    val recentFirst: List<Txn> get() = txns.sortedWith(compareByDescending<Txn> { it.day }.thenByDescending { it.id })

    fun forMonth(
        date: Int = FinanceDate.today()
    ): FinanceData {
        return forPeriod(
            period = ReportPeriod.MONTH,
            date = date
        )
    }

    fun forRange(range: DateRange): FinanceData {

        val filteredTxns = txns.filter {
            range.containsDate(it.day)
        }

        return copy(txns = filteredTxns)
    }

    fun forPeriod(
        period: ReportPeriod,
        date: Int = FinanceDate.today(),
        offset: Int = 0
    ): FinanceData {

        val range = ReportDateUtils.getRange(
            period = period,
            date = date,
            offset = offset
        )

        return forRange(range)
    }

    fun walletName(id: String) = wallets.firstOrNull { it.id == id }?.name ?: "?"
    fun group(id: String) = groups.firstOrNull { it.id == id }

    fun spent(categoryId: String): Long =
        txns.filter { it.type == TxType.EXPENSE && it.categoryId == categoryId }.sumOf { it.amount }

    fun budgetStatuses(): List<BudgetStatus> = budgets.map { BudgetStatus(Catalog.category(it.categoryId), it.limit, spent(it.categoryId)) }

    fun expenseByCategory(): List<Pair<Category, Long>> =
        Catalog.categories.filter { it.type == TxType.EXPENSE }
            .map { it to spent(it.id) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }

    // ---- Thao tác ----
    private fun nextId(): Long {
        val maxTxn = txns.maxOfOrNull { it.id } ?: 0L
        val maxWallet = wallets.mapNotNull { it.id.removePrefix("w").toLongOrNull() }.maxOrNull() ?: 0L
        return maxOf(100L, maxTxn + 1, maxWallet + 1)
    }

    private fun List<Wallet>.adjust(walletId: String, delta: Long) =
        map { if (it.id == walletId) it.copy(balance = it.balance + delta) else it }

    fun addTxn(
        title: String,
        amount: Long,
        type: TxType,
        categoryId: String,
        walletId: String,
        toWalletId: String? = null,
        day: Int = FinanceDate.today()
    ): FinanceData {
        require(FinanceDate.isValid(day)) {
            "Ngày giao dịch không hợp lệ"
        }

        val t = Txn(
            id = nextId(),
            title = title,
            categoryId = categoryId,
            walletId = walletId,
            toWalletId = toWalletId,
            amount = amount,
            type = type,
            day = day
        )

        val w = when (type) {
            TxType.EXPENSE ->
                wallets.adjust(walletId, -amount)

            TxType.INCOME ->
                wallets.adjust(walletId, amount)

            TxType.TRANSFER -> {
                requireNotNull(toWalletId) {
                    "Chưa chọn ví đích"
                }

                require(walletId != toWalletId) {
                    "Ví nguồn và ví đích phải khác nhau"
                }

                require(wallets.any { it.id == toWalletId }) {
                    "Ví đích không tồn tại"
                }

                require(wallets.any { it.id == walletId }) {
                    "Ví nguồn không tồn tại"
                }

                wallets
                    .adjust(walletId, -amount)
                    .adjust(toWalletId, amount)
            }
        }

        return copy(
            txns = listOf(t) + txns,
            wallets = w
        )
    }

    /** Xóa giao dịch và hoàn lại số dư ví. */
    fun deleteTxn(t: Txn): FinanceData {
        if (t !in txns) return this
        val w = when (t.type) {
            TxType.EXPENSE -> wallets.adjust(t.walletId, t.amount)
            TxType.INCOME -> wallets.adjust(t.walletId, -t.amount)
            TxType.TRANSFER -> wallets.adjust(t.walletId, t.amount).let { l -> t.toWalletId?.let { l.adjust(it, -t.amount) } ?: l }
        }
        return copy(txns = txns - t, wallets = w)
    }

    fun addWallet(name: String, balance: Long) = copy(wallets = wallets + Wallet("w${nextId()}", name, balance, "wallet"))

    fun addBudget(categoryId: String, limit: Long) = copy(budgets = budgets + Budget(categoryId, limit))

    fun deposit(goalIndex: Int, amount: Long) =
        copy(goals = goals.mapIndexed { i, g -> if (i == goalIndex) g.copy(saved = g.saved + amount) else g })

    fun addGroup(group: Group) = copy(groups = groups + group)

    private fun updateGroup(id: String, change: (Group) -> Group) = copy(groups = groups.map { if (it.id == id) change(it) else it })

    fun addGroupExpense(groupId: String, expense: GroupExpense) = updateGroup(groupId) { it.copy(expenses = it.expenses + expense) }

    fun markPaid(groupId: String, transfer: Transfer) = updateGroup(groupId) { it.copy(paid = it.paid + transfer) }
}
