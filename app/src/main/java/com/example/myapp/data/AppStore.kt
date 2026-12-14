package com.example.myapp.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Kho dữ liệu tạm thời trong bộ nhớ (dữ liệu mẫu của dự án) để chạy thử giao diện.
 * Được lưu bền vững bằng Room qua Persistence; giai đoạn sau thêm Firebase đồng bộ.
 */
object AppStore {
    const val TODAY = 7 // 07/12/2026
    const val ME = "m1"
    private val weekdays = arrayOf("Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy", "Chủ nhật")

    val categories = listOf(
        Category("food", "Ăn uống", Icons.Rounded.Restaurant, TxType.EXPENSE),
        Category("transport", "Đi lại", Icons.Rounded.DirectionsCar, TxType.EXPENSE),
        Category("shopping", "Mua sắm", Icons.Rounded.ShoppingBag, TxType.EXPENSE),
        Category("bills", "Hóa đơn", Icons.Rounded.Bolt, TxType.EXPENSE),
        Category("health", "Sức khỏe", Icons.Rounded.LocalHospital, TxType.EXPENSE),
        Category("edu", "Học tập", Icons.Rounded.MenuBook, TxType.EXPENSE),
        Category("salary", "Lương", Icons.Rounded.Payments, TxType.INCOME),
        Category("gift", "Quà tặng", Icons.Rounded.CardGiftcard, TxType.INCOME),
        Category("transfer", "Chuyển ví", Icons.Rounded.SwapHoriz, TxType.TRANSFER),
    )

    fun category(id: String) = categories.firstOrNull { it.id == id } ?: categories.first()

    val wallets = mutableStateListOf(
        Wallet("cash", "Tiền mặt", 2_350_000, Icons.Rounded.Payments),
        Wallet("vcb", "Vietcombank", 14_100_000, Icons.Rounded.AccountBalance),
        Wallet("momo", "MoMo", 2_000_000, Icons.Rounded.AccountBalanceWallet),
    )

    fun wallet(id: String) = wallets.firstOrNull { it.id == id } ?: wallets.first()

    private var nextId = 100L

    /** Sau khi nạp từ DB, đặt lại bộ đếm id để không trùng id đã lưu. */
    fun syncNextId() {
        val maxTxn = txns.maxOfOrNull { it.id } ?: 0L
        val maxWallet = wallets.mapNotNull { it.id.removePrefix("w").toLongOrNull() }.maxOrNull() ?: 0L
        nextId = maxOf(100L, maxTxn + 1, maxWallet + 1)
    }

    val txns = mutableStateListOf(
        Txn(1, "Bún chả Hàng Mành", "food", "cash", amount = 65_000, type = TxType.EXPENSE, day = 7),
        Txn(2, "Highlands Coffee", "food", "momo", amount = 59_000, type = TxType.EXPENSE, day = 7),
        Txn(3, "Lương tháng 12", "salary", "vcb", amount = 12_000_000, type = TxType.INCOME, day = 5),
        Txn(4, "Grab đi làm", "transport", "momo", amount = 42_000, type = TxType.EXPENSE, day = 5),
        Txn(5, "Chuyển sang MoMo", "transfer", "vcb", toWalletId = "momo", amount = 500_000, type = TxType.TRANSFER, day = 5),
        Txn(6, "Ăn tối cùng nhóm", "food", "vcb", amount = 1_126_000, type = TxType.EXPENSE, day = 4),
        Txn(7, "Tiền điện tháng 11", "bills", "vcb", amount = 850_000, type = TxType.EXPENSE, day = 3),
        Txn(8, "Đổ xăng", "transport", "cash", amount = 358_000, type = TxType.EXPENSE, day = 3),
        Txn(9, "Uniqlo", "shopping", "vcb", amount = 400_000, type = TxType.EXPENSE, day = 3),
        Txn(10, "Giày thể thao", "shopping", "vcb", amount = 2_100_000, type = TxType.EXPENSE, day = 2),
        Txn(11, "Đi chợ tuần", "food", "cash", amount = 800_000, type = TxType.EXPENSE, day = 2),
        Txn(12, "Vé tháng xe buýt", "transport", "cash", amount = 400_000, type = TxType.EXPENSE, day = 1),
        Txn(13, "Siêu thị", "food", "momo", amount = 500_000, type = TxType.EXPENSE, day = 1),
        Txn(14, "Internet", "bills", "vcb", amount = 130_000, type = TxType.EXPENSE, day = 1),
    )

    val budgets = mutableStateListOf(
        Budget("food", 3_000_000),
        Budget("transport", 2_000_000),
        Budget("shopping", 2_000_000),
    )

    val goals = mutableStateListOf(
        Goal("Quỹ du lịch Nhật", 20_000_000, 7_500_000),
        Goal("Mua laptop", 25_000_000, 11_000_000),
    )

    val groups = mutableStateListOf(
        Group(
            "dalat", "Đi Đà Lạt",
            listOf(Member("m1", "An"), Member("m2", "Bình"), Member("m3", "Chi")),
            listOf(
                GroupExpense(1, "Tiền xe", "m1", 600_000, listOf("m1", "m2", "m3")),
                GroupExpense(2, "Ăn trưa", "m2", 300_000, listOf("m1", "m2", "m3")),
            ),
        ),
        Group(
            "tro", "Nhà trọ",
            listOf(Member("m1", "An"), Member("m4", "Dũng")),
            listOf(GroupExpense(3, "Tiền điện nước", "m4", 420_000, listOf("m1", "m4"))),
        ),
    )

    // ---- Điều hướng đơn giản (tồn tại cùng tiến trình nên không mất khi xoay màn hình) ----
    val nav = mutableStateListOf<Route>(Route.Intro)
    var tab by mutableIntStateOf(0)

    fun push(r: Route) { nav.add(r) }
    fun pop() { if (nav.size > 1) nav.removeAt(nav.lastIndex) }
    fun reset(r: Route) { nav.clear(); nav.add(r); tab = 0 }

    // ---- Cài đặt ----
    var hideBalance by mutableStateOf(false)
    var darkMode by mutableStateOf<Boolean?>(null) // null = theo hệ thống
    var pinEnabled by mutableStateOf(false)
    var biometricEnabled by mutableStateOf(false)
    var ocrDraftTitle by mutableStateOf("Highlands Coffee")

    // ---- Tính toán ----
    val totalBalance: Long get() = wallets.sumOf { it.balance }
    val monthIncome: Long get() = txns.filter { it.type == TxType.INCOME }.sumOf { it.amount }
    val monthExpense: Long get() = txns.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
    val prevMonthExpense: Long = 7_420_000

    fun spent(categoryId: String): Long =
        txns.filter { it.type == TxType.EXPENSE && it.categoryId == categoryId }.sumOf { it.amount }

    fun expenseByCategory(): List<Pair<Category, Long>> =
        categories.filter { it.type == TxType.EXPENSE }
            .map { it to spent(it.id) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }

    fun dayLabel(day: Int): String {
        val d = "%02d/12".format(day)
        return if (day == TODAY) "Hôm nay · $d" else "${weekdays[day % 7]} · $d"
    }

    // ---- Thao tác ----
    private fun adjust(walletId: String, delta: Long) {
        val i = wallets.indexOfFirst { it.id == walletId }
        if (i >= 0) wallets[i] = wallets[i].copy(balance = wallets[i].balance + delta)
    }

    fun addTxn(
        title: String, amount: Long, type: TxType, categoryId: String,
        walletId: String, toWalletId: String? = null, day: Int = TODAY,
    ) {
        val t = Txn(nextId++, title, categoryId, walletId, toWalletId, amount, type, day)
        txns.add(0, t)
        when (type) {
            TxType.EXPENSE -> adjust(walletId, -amount)
            TxType.INCOME -> adjust(walletId, amount)
            TxType.TRANSFER -> { adjust(walletId, -amount); toWalletId?.let { adjust(it, amount) } }
        }
    }

    fun deleteTxn(t: Txn) {
        when (t.type) {
            TxType.EXPENSE -> adjust(t.walletId, t.amount)
            TxType.INCOME -> adjust(t.walletId, -t.amount)
            TxType.TRANSFER -> { adjust(t.walletId, t.amount); t.toWalletId?.let { adjust(it, -t.amount) } }
        }
        txns.remove(t)
    }

    fun addWallet(name: String, balance: Long) {
        wallets.add(Wallet("w${nextId++}", name, balance, Icons.Rounded.AccountBalanceWallet))
    }

    fun group(id: String) = groups.first { it.id == id }
}
