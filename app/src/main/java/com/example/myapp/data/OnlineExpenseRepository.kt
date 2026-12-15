package com.example.myapp.data

import com.google.firebase.firestore.*
import com.google.firebase.firestore.Query.Direction.DESCENDING
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class OnlineExpense(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val amount: Long = 0,
    val paidBy: String,
    val participants: List<String>,
    val author: String
) {
    fun validate(
        group: SharedGroup,
        uid: String
    ) {
        require(
            author == uid && group.isMember(uid)
        ) {
            "Tài khoản không hợp lệ"
        }

        require(title.trim().length in 1..100) {
            "Nhập nội dung từ 1 đến 100 ký tự"
        }

        require(amount in 1L..999_999_999_999L) {
            "Nhập số tiền dương, tối đa 12 chữ số"
        }

        require(group.isMember(paidBy)) {
            "Người trả không thuộc nhóm"
        }

        require(
            participants.isNotEmpty()
                    && participants.all(group::isMember)
                    && participants.distinct().size == participants.size
        ) {
            "Kiểm tra người cùng chia"
        }
    }
}

data class ExpenseBook(
    val uid: String = "",
    val names: Map<String, String> = emptyMap(),
    val rows: List<OnlineExpense> = emptyList(),
    val error: String? = null,
    val payments: List<Payment> = emptyList()
) {
    fun label(id: String): String {
        if (id == uid) return "Bạn"
        return (names[id] ?: "Thành viên") + " · " + id.takeLast(6)
    }
}

class OnlineExpenseRepository(
    private val db: FirebaseFirestore
) {
    private fun groupRef(id: String) = db.collection("sharedGroups").document(id)

    private fun Query.confirmed() =
        snapshots(MetadataChanges.INCLUDE)
            .filter { !it.metadata.isFromCache && !it.metadata.hasPendingWrites() }
            .map { it.documents }

    private fun readPayment(
        doc: DocumentSnapshot
    ) = Payment(
        id = doc.id,
        transfer = Transfer(
            requireNotNull(
                doc.getString("sender")
            ),

            requireNotNull(
                doc.getString("receiver")
            ),

            requireNotNull(
                doc.getLong("amount")
            )
        ),
        status = requireNotNull(
            doc.getString("status")
        )
    )

    fun observe(
        id: String,
        uid: String
    ): Flow<ExpenseBook> {
        val ref = groupRef(id)
        return combine(
            ref.collection("names")
                .confirmed(),

            ref.collection("expenses")
                .orderBy("createdAt", DESCENDING)
                .confirmed(),

            ref.collection("payments")
                .orderBy("createdAt", DESCENDING)
                .confirmed()

        ) { profiles, docs, receipts ->
            val names = profiles.associate {
                it.id to requireNotNull(
                    it.getString("name")
                )
            }

            val rows = docs.map { d ->
                OnlineExpense(
                    id = d.id,
                    title = requireNotNull(
                        d.getString("title")
                    ),
                    amount = requireNotNull(
                        d.getLong("amount")
                    ),
                    paidBy = requireNotNull(
                        d.getString("paidBy")
                    ),
                    participants =
                        (d.get("participants") as List<*>)
                            .map { it as String },
                    author = requireNotNull(
                        d.getString("author")
                    )
                )
            }

            ExpenseBook(
                uid,
                names,
                rows,
                payments = receipts.map(::readPayment)
            )
        }
    }

    suspend fun rename(
        id: String,
        uid: String,
        name: String
    ) {
        require(name.trim().length in 1..40) {
            "Tên cần từ 1 đến 40 ký tự"
        }

        val ref = groupRef(id).collection("names").document(uid)

        db.runTransaction { tx ->
            tx.set(ref, mapOf("name" to name.trim()))

            Unit

        }.await()
    }

    suspend fun add(
        group: SharedGroup,
        uid: String,
        row: OnlineExpense
    ) {
        row.validate(group, uid)
        val ref = groupRef(group.id).collection("expenses").document(row.id)

        db.runTransaction { tx ->
            tx.set(ref, mapOf(
                    "title" to row.title.trim(),
                    "amount" to row.amount,
                    "paidBy" to row.paidBy,
                    "participants" to row.participants,
                    "author" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            Unit

        }.await()
    }

    suspend fun report(
        id: String,
        uid: String,
        book: ExpenseBook,
        t: Transfer
    ) {
        require(uid == book.uid && uid == t.from) {
            "Sai người gửi"
        }

        val mine = book.payments.filter { it.transfer.from == uid }

        require(
            mine.none { it.status == "pending" }
        ) {
            "Đang chờ xác nhận"
        }

        val seq = mine.size

        val ref = groupRef(id)
            .collection("payments")
            .document("${uid}_$seq")

        db.runTransaction { tx ->
            require(!tx.get(ref).exists()) {
                "Đã ghi nhận. Hãy kiểm tra lại."
            }

            tx.set(
                ref,
                mapOf(
                    "sender" to uid,
                    "receiver" to t.to,
                    "amount" to t.amount,
                    "seq" to seq,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            Unit

        }.await()
    }

    suspend fun resolve(
        id: String,
        uid: String,
        p: Payment,
        status: String
    ) {
        require(
            (uid == p.transfer.to && status in listOf("confirmed", "rejected"))
                    ||
                    (uid == p.transfer.from && status == "cancelled")

        ) {
            "Bạn không được thực hiện thao tác này"
        }

        val ref = groupRef(id)
            .collection("payments")
            .document(p.id)

        db.runTransaction { tx ->
            val doc = tx.get(ref)

            require(
                p.status == "pending" && doc.exists() && readPayment(doc) == p
            ) {
                "Yêu cầu đã thay đổi"
            }

            tx.update(
                ref,

                mapOf<String, Any>(
                    "status" to status,
                    "resolvedAt" to FieldValue.serverTimestamp()
                )
            )

            Unit

        }.await()
    }
}