package com.example.myapp.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.abs

enum class TxType(val label: String) { EXPENSE("Chi tiêu"), INCOME("Thu nhập"), TRANSFER("Chuyển ví") }

data class Category(val id: String, val name: String, val icon: ImageVector, val type: TxType)

data class Wallet(val id: String, val name: String, val balance: Long, val icon: ImageVector)

data class Txn(
    val id: Long,
    val title: String,
    val categoryId: String,
    val walletId: String,
    val toWalletId: String? = null,
    val amount: Long,
    val type: TxType,
    val day: Int, // ngày trong tháng 12/2026
)

data class Budget(val categoryId: String, val limit: Long)

data class Goal(val name: String, val target: Long, val saved: Long)

data class Member(val id: String, val name: String)

data class GroupExpense(
    val id: Long,
    val title: String,
    val paidBy: String,
    val amount: Long,
    val participants: List<String>,
)

data class Transfer(val from: String, val to: String, val amount: Long)

class Group(val id: String, val name: String, val members: List<Member>, initial: List<GroupExpense>) {
    val expenses = mutableStateListOf<GroupExpense>().also { it.addAll(initial) }
    val paid = mutableStateListOf<Transfer>()

    val total: Long get() = expenses.sumOf { it.amount }

    fun memberName(id: String) = members.firstOrNull { it.id == id }?.name ?: "?"

    /** Số dư từng người: dương = được nhận lại, âm = còn nợ. */
    fun balances(): Map<String, Long> {
        val b = members.associate { it.id to 0L }.toMutableMap()
        for (e in expenses) {
            b[e.paidBy] = (b[e.paidBy] ?: 0L) + e.amount
            val share = e.amount / e.participants.size
            e.participants.forEach { b[it] = (b[it] ?: 0L) - share }
        }
        for (t in paid) {
            b[t.from] = (b[t.from] ?: 0L) + t.amount
            b[t.to] = (b[t.to] ?: 0L) - t.amount
        }
        return b
    }

    /** Gợi ý thanh toán tối thiểu số giao dịch. */
    fun suggestions(): List<Transfer> {
        val b = balances()
        val debtors = b.entries.filter { it.value < 0 }.sortedBy { it.value }.map { it.key to -it.value }.toMutableList()
        val creditors = b.entries.filter { it.value > 0 }.sortedByDescending { it.value }.map { it.key to it.value }.toMutableList()
        val res = mutableListOf<Transfer>()
        var i = 0
        var j = 0
        while (i < debtors.size && j < creditors.size) {
            val pay = minOf(debtors[i].second, creditors[j].second)
            if (pay > 0) res.add(Transfer(debtors[i].first, creditors[j].first, pay))
            debtors[i] = debtors[i].first to (debtors[i].second - pay)
            creditors[j] = creditors[j].first to (creditors[j].second - pay)
            if (debtors[i].second == 0L) i++
            if (creditors[j].second == 0L) j++
        }
        return res
    }
}

sealed interface Route {
    data object Intro : Route
    data object Login : Route
    data object Register : Route
    data object Forgot : Route
    data object Main : Route
    data class AddTxn(val type: TxType = TxType.EXPENSE) : Route
    data object Scan : Route
    data object ConfirmOcr : Route
    data object Plan : Route
    data object Wallets : Route
    data object Categories : Route
    data object Security : Route
    data object Lock : Route
    data object JoinGroup : Route
    data object AddGroup : Route
    data class GroupDetail(val id: String) : Route
    data class AddGroupExpense(val id: String) : Route
}

/** Định dạng tiền Việt: 18.450.000 đ */
fun Long.vnd(): String {
    val s = abs(this).toString()
    val sb = StringBuilder()
    s.reversed().forEachIndexed { i, ch ->
        if (i > 0 && i % 3 == 0) sb.append('.')
        sb.append(ch)
    }
    return sb.reverse().toString() + " đ"
}

fun Long.vndSigned(plus: Boolean) = (if (plus) "+" else "−") + vnd()
