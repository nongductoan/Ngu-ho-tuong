package com.example.myapp

import com.example.myapp.data.*
import org.junit.Assert.*
import org.junit.Test

class PaymentTest {
    private val group = SharedGroup(
        "g",
        "Du lịch",
        "a",
        listOf("a", "b")
    )

    private val row = OnlineExpense(
        title = "Ăn tối",
        amount = 120001L,
        paidBy = "a",
        participants = listOf("b", "a"),
        author = "b"
    )

    private val book = ExpenseBook(
        uid = "b",
        rows = listOf(row)
    )

    private val t = Transfer(
        "b",
        "a",
        60000L
    )

    @Test
    fun sameRemainderForBothAccounts() {
        val debt = book.summary(group)!!

        assertEquals(mapOf("a" to 60000L, "b" to -60000L), debt.balances)

        assertEquals(listOf(t), debt.plan)

        assertEquals(debt, book.copy(uid = "a").summary(group))

        assertNull(book.copy(uid = "c").summary(group))
    }

    @Test
    fun onlyConfirmedReducesDebt() {
        for (s in listOf("pending", "rejected", "cancelled", "confirmed")) {
            val paid = book.copy(
                payments = listOf(
                    Payment(
                        "b_0",
                        t,
                        s
                    )
                )
            )

            val debt = paid.summary(group)!!

            assertEquals(0L, debt.balances.values.sum())

            assertEquals(s == "confirmed", debt.plan.isEmpty())
        }
    }

    @Test
    fun findsFourInsteadOfFive() {
        val g = group.copy(
            memberUids = listOf(
                "a", "b", "c",
                "x", "y", "z"
            )
        )

        fun cost(
            p: String,
            u: String,
            v: Long
        ) = row.copy(
            paidBy = p,
            participants = listOf(u),
            amount = v
        )

        val b = book.copy(
            rows = listOf(
                cost("a", "x", 8),
                cost("b", "y", 7),
                cost("b", "z", 2),
                cost("c", "z", 4)
            )
        )

        val result = b.summary(g)!!

        assertEquals(4, result.plan.size)

        val paid = result.plan.mapIndexed { i, step ->
            Payment(
                i.toString(),
                step,
                "confirmed"
            )
        }

        assertTrue(b.copy(payments = paid).summary(g)!!.balances.values.all { it == 0L })
    }

    @Test
    fun voidKeepsHistoryButRemovesDebt() {
        val b = book.copy(
            rows = listOf(
                row.copy(voided = true)
            )
        )

        assertEquals(1, b.rows.size)

        assertTrue(b.summary(group)!!.balances.values.all { it == 0L })
    }

    @Test
    fun reversalNeedsBothSides() {
        val p = Payment(
            "b_0",
            t,
            "confirmed"
        )

        val undo = p.copy(
            status = "undo"
        )

        assertTrue(p.allows("a", "undo"))

        assertFalse(p.allows("b", "undo"))

        assertFalse(undo.allows("a", "reversed"))

        assertTrue(undo.allows("b", "reversed"))

        fun state(s: String) = book.copy(
            payments = listOf(p.copy(status = s))
        ).summary(group)!!

        assertTrue(state("undo").plan.isEmpty())

        assertEquals(listOf(t), state("reversed").plan)

        assertFalse(state("confirmed").fits(t))
    }

    @Test
    fun exitKeepsOldOrderAndDoesNotExposeGroup() {
        assertFalse(book.canLeave(group, book.summary(group)!!))

        val paid = book.copy(
            payments = listOf(
                Payment(
                    "b_0",
                    t,
                    "confirmed"
                )
            )
        )

        assertTrue(paid.canLeave(group, paid.summary(group)!!))

        val left = group.copy(
            memberUids = listOf("a"),
            ledgerUids = listOf("a", "b")
        )

        assertNull(paid.summary(left))

        val owner = paid.copy(uid = "a")

        assertEquals(owner.summary(group), owner.summary(left))

        assertFalse(owner.canLeave(left, owner.summary(left)!!))

        val back = left.copy(
            memberUids = listOf("a", "c", "b")
        )

        assertEquals(listOf("a", "b", "c"), back.accountingOrder)
    }

    @Test
    fun largeBookStaysBalanced() {
        val many = book.copy(
            rows = List(10000) {
                row.copy(
                    id = it.toString()
                )
            }
        )

        val net = many.summary(group)!!.balances

        assertEquals(600000000L, net.getValue("a").toLong())

        assertEquals(0L, net.values.sum())
    }
}