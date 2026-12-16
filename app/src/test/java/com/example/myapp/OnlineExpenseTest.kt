package com.example.myapp

import com.example.myapp.data.OnlineExpense
import com.example.myapp.data.SharedGroup
import org.junit.Assert.assertThrows
import org.junit.Test

class OnlineExpenseTest {
    private val group = SharedGroup(
        id = "g",
        name = "Du lịch",
        ownerUid = "a",
        memberUids = listOf("a", "b")
    )

    private val row = OnlineExpense(
        title = "Ăn tối",
        amount = 120001L,
        paidBy = "a",
        participants = listOf("a", "b"),
        author = "b"
    )

    @Test
    fun memberCanRecordForAnotherPayer() {
        row.validate(group, "b")

        row.copy(
            participants = listOf("b")
        ).validate(group, "b")
    }

    @Test
    fun invalidInputsAreRejected() {
        listOf(
            row.copy(amount = 0),

            row.copy(amount = -1),

            row.copy(amount = 1_000_000_000_000L),

            row.copy(title = " "),

            row.copy(paidBy = "c"),

            row.copy(author = "a"),

            row.copy(participants = emptyList()),

            row.copy(participants = listOf("a", "a")),

            row.copy(participants = listOf("c"))

        ).forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) {
                invalid.validate(group, "b")
            }
        }
    }
}