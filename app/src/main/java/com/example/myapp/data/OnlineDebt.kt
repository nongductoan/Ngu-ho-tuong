package com.example.myapp.data

data class Payment(
    val id: String,
    val transfer: Transfer,
    val status: String
)

data class DebtSummary(
    val balances: Map<String, Long>,
    val plan: List<Transfer>
)

fun ExpenseBook.summary(
    group: SharedGroup
): DebtSummary? {
    if (
        !group.isMember(uid) ||
        error != null
    ) {
        return null
    }

    val ledger = Group(
        id = group.id,
        name = group.name,
        members = group.accountingOrder.map {
            Member(
                it,
                names[it] ?: it
            )
        },
        expenses = rows
            .filterNot { it.voided }
            .mapIndexed { i, row ->
                GroupExpense(
                    id = i.toLong(),
                    title = row.title,
                    paidBy = row.paidBy,
                    amount = row.amount,
                    participants = row.participants
                )
        },
        paid = payments
            .filter { it.status == "confirmed" || it.status == "undo" }
            .map { it.transfer }
    )

    if (ledger.dataError() != null) {
        return null
    }

    val balances = ledger.balances()

    val active = balances.filterValues {
        it != 0L
    }

    val plan = if (active.size <= 8) {
        shortestPlan(active)

    } else {
        ledger.suggestions()
    }

    return DebtSummary(
        balances,
        plan
    )
}

private fun shortestPlan(
    net: Map<String, Long>
): List<Transfer> {
    val ids = net.keys.toList()
    val cache = mutableMapOf<List<Long>, List<Transfer>>()

    fun solve(
        b: List<Long>
    ): List<Transfer> {
        cache[b]?.let {
            return it
        }

        val i = b.indexOfFirst {
            it != 0L
        }

        if (i == -1) {
            return emptyList()
        }

        var best: List<Transfer>? = null

        for (j in i + 1 until b.size) {
            if (
                b[j] == 0L ||
                (b[i] < 0) == (b[j] < 0)
            ) {
                continue
            }

            val from = if (b[i] < 0) i else j

            val to = if (b[i] > 0) i else j

            val amount = minOf(
                -b[from],
                b[to]
            )
            val next = b.toMutableList()

            next[from] += amount

            next[to] -= amount

            val path = listOf(
                Transfer(
                    ids[from],
                    ids[to],
                    amount
                )
            ) + solve(next)

            if (best == null || path.size < best.size) {
                best = path
            }
        }

        val result = checkNotNull(best)

        cache[b] = result

        return result
    }

    return solve(
        ids.map {
            net.getValue(it)
        }
    )
}

fun Payment.allows(
    uid: String,
    next: String
): Boolean {
    val sender = uid == transfer.from

    val receiver = uid == transfer.to

    return when (status) {
        "pending" -> (receiver && next in listOf("confirmed", "rejected")) || (sender && next == "cancelled")
        "confirmed" -> receiver && next == "undo"
        "undo" -> (sender && next == "reversed") || ( (sender || receiver) && next == "confirmed" )
        else -> false
    }
}

fun ExpenseBook.canLeave(
    group: SharedGroup,
    debt: DebtSummary
): Boolean =
    group.isMember(uid) &&
            !group.isOwner(uid) &&
            debt.balances[uid] == 0L &&
            payments.none {
                it.status in listOf("pending", "undo") && (it.transfer.from == uid || it.transfer.to == uid)
            }

fun DebtSummary.fits(t: Transfer): Boolean = t.amount > 0 && (balances[t.from] ?: 0L) <= -t.amount && (balances[t.to] ?: 0L) >= t.amount