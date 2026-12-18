package com.example.myapp.data

data class SharedGroup(
    val id: String,
    val name: String,
    val ownerUid: String,
    val memberUids: List<String>,
    val ledgerUids: List<String> = emptyList()
) {
    val accountingOrder
        get() = (ledgerUids + memberUids).distinct()

    // Số lượng thành viên đã liên kết tài khoản
    val memberCount: Int
        get() = memberUids.size

    // Kiểm tra chủ nhóm
    fun isOwner(uid: String): Boolean {
        return ownerUid == uid
    }

    // Kiểm tra thành viên
    fun isMember(uid: String): Boolean {
        return uid in memberUids
    }

    companion object {
        fun fromDocument(
            id: String,
            fields: Map<String, Any?>
        ): SharedGroup {

            require(id.isNotBlank()) {
                "ID nhóm không hợp lệ"
            }

            val name = (fields["name"] as? String)
                ?.trim()
                .orEmpty()

            val ownerUid = fields["ownerUid"] as? String

            val rawMembers = fields["memberUids"] as? List<*>

            require(name.isNotBlank()) {
                "Tên nhóm không hợp lệ"
            }

            require(!ownerUid.isNullOrBlank()) {
                "Không tìm thấy chủ nhóm"
            }

            require(!rawMembers.isNullOrEmpty()) {
                "Danh sách thành viên trống"
            }

            val members = rawMembers.map { value ->

                require(value is String && value.isNotBlank()) {
                    "UID thành viên không hợp lệ"
                }

                value
            }

            require(members.distinct().size == members.size) {
                "UID thành viên bị trùng"
            }

            require(ownerUid in members) {
                "Chủ nhóm phải thuộc danh sách thành viên"
            }

            return SharedGroup(
                id = id,
                name = name,
                ownerUid = ownerUid,
                memberUids = members,
                ledgerUids = (fields["ledgerUids"] as? List<*>)?.map { it as String }.orEmpty()
            )
        }
    }
}

data class SharedExpense(
    val id: String,
    val title: String,
    val amount: Long,
    val paidByUid: String,
    val participantUids: List<String>,
    val categoryId: String = "food",
    val createdAt: Long = 0L,
) {
    fun toDocument(): Map<String, Any> = mapOf(
        "title" to title,
        "amount" to amount,
        "paidByUid" to paidByUid,
        "participantUids" to participantUids,
        "categoryId" to categoryId,
        "createdAt" to createdAt,
    )

    companion object {
        fun fromDocument(id: String, fields: Map<String, Any?>): SharedExpense {
            val title = (fields["title"] as? String)?.trim().orEmpty()
            val amount = (fields["amount"] as? Number)?.toLong() ?: 0L
            val paidByUid = (fields["paidByUid"] as? String).orEmpty()
            val participants = (fields["participantUids"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.filter { it.isNotBlank() }
                .orEmpty()
            val categoryId = (fields["categoryId"] as? String)?.takeIf { it.isNotBlank() } ?: "food"
            val createdAt = (fields["createdAt"] as? Number)?.toLong() ?: 0L
            return SharedExpense(
                id = id,
                title = title,
                amount = amount,
                paidByUid = paidByUid,
                participantUids = participants,
                categoryId = categoryId,
                createdAt = createdAt,
            )
        }
    }
}