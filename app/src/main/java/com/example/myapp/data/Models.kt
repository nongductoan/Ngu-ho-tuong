package com.example.myapp.data

import kotlin.math.abs

/** Model thuần Kotlin (không phụ thuộc Android/Compose) và bất biến. */

enum class TxType(val label: String) { EXPENSE("Chi tiêu"), INCOME("Thu nhập"), TRANSFER("Chuyển ví") }

data class Category(val id: String, val name: String, val type: TxType)

/** [iconKey]: "cash", "bank" hoặc "wallet"; tầng giao diện đổi sang biểu tượng. */
data class Wallet(val id: String, val name: String, val balance: Long, val iconKey: String)

data class Txn(
    val id: Long,
    val title: String,
    val categoryId: String,
    val walletId: String,
    val toWalletId: String? = null,
    val amount: Long,
    val type: TxType,
    val day: Int, // Ngày giao dịch theo định dạng YYYYMMDD
)

data class Budget(val categoryId: String, val limit: Long)

data class Goal(
    val name: String,
    val target: Long,
    val saved: Long
) {

    // Số tiền còn thiếu
    val remaining: Long
        get() = (target - saved).coerceAtLeast(0L)

    // Đã hoàn thành hay chưa
    val isCompleted: Boolean
        get() = target > 0L && saved >= target

    // Tỷ lệ hoàn thành
    val progress: Float
        get() = if (target > 0L) {
            (saved.toFloat() / target.toFloat())
                .coerceIn(0f, 1f)
        } else {
            0f
        }

    // Phần trăm hoàn thành
    val percentage: Int
        get() = when {
            target <= 0L -> 0
            isCompleted -> 100
            else -> (saved.toDouble() * 100 / target)
                .toInt()
                .coerceIn(0, 99)
        }
}

data class Member(val id: String, val name: String)

data class GroupExpense(
    val id: Long,
    val title: String,
    val paidBy: String,
    val amount: Long,
    val participants: List<String>,
)

data class Transfer(val from: String, val to: String, val amount: Long)

data class Group(
    val id: String,
    val name: String,
    val members: List<Member>,
    val expenses: List<GroupExpense> = emptyList(),
    val paid: List<Transfer> = emptyList(),
) {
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
