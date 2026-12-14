package com.example.myapp.data

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myapp.data.db.AppDatabase
import com.example.myapp.data.db.DataDatabase
import com.example.myapp.data.db.BudgetEntity
import com.example.myapp.data.db.DbData
import com.example.myapp.data.db.GoalEntity
import com.example.myapp.data.db.GroupEntity
import com.example.myapp.data.db.GroupExpenseEntity
import com.example.myapp.data.db.MemberEntity
import com.example.myapp.data.db.PaidEntity
import com.example.myapp.data.db.TxnEntity
import com.example.myapp.data.db.WalletEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Lưu AppStore xuống Room. Khi mở app: đọc DB (nếu trống thì dùng dữ liệu mẫu).
 * Sau đó mọi thay đổi trên danh sách giao diện được ghi lại tự động (snapshotFlow).
 */
object Persistence {
    var ready by mutableStateOf(false)
        private set
    private var started = false
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private lateinit var seed: DbData

    /** Gọi một lần khi mở app: nếu đã có phiên đăng nhập thì nạp dữ liệu của user đó. */
    fun start(context: Context) {
        if (started) return
        started = true
        seed = capture() // dữ liệu mẫu ban đầu (AppStore vừa khởi tạo xong, trên luồng chính)
        AppStore.syncNextId()
        if (Auth.signedIn) scope.launch { try { openUser(context, Auth.email) } finally { ready = true } } else ready = true
    }

    /** Nạp dữ liệu của [email] vào AppStore rồi tự ghi lại mọi thay đổi vào database riêng của user đó. */
    suspend fun openUser(context: Context, email: String) {
        closeUser()
        val dao = DataDatabase.forUser(context, email).dao()
        var saved = dao.load()
        if (saved.wallets.isEmpty()) {
            // Dữ liệu cũ (trước khi tách theo user) chuyển cho tài khoản đầu tiên đăng nhập.
            val legacy = AppDatabase.get(context).dao()
            val old = legacy.load()
            if (old.wallets.isNotEmpty()) { saved = old; legacy.replaceAll(DbData(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())) }
        }
        apply(if (saved.wallets.isNotEmpty()) saved else seed)
        job = scope.launch { snapshotFlow { capture() }.collectLatest { dao.replaceAll(it) } }
    }

    /** Đăng xuất: ngừng ghi và đưa AppStore về dữ liệu mẫu để không lộ dữ liệu của user trước. */
    suspend fun closeUser() {
        job?.cancelAndJoin(); job = null
        if (::seed.isInitialized) apply(seed)
        AppStore.tab = 0
    }

    private fun iconKey(i: ImageVector) = when (i) {
        Icons.Rounded.Payments -> "cash"
        Icons.Rounded.AccountBalance -> "bank"
        else -> "wallet"
    }

    private fun iconOf(key: String) = when (key) {
        "cash" -> Icons.Rounded.Payments
        "bank" -> Icons.Rounded.AccountBalance
        else -> Icons.Rounded.AccountBalanceWallet
    }

    private fun capture(): DbData {
        val s = AppStore
        val members = mutableListOf<MemberEntity>()
        val expenses = mutableListOf<GroupExpenseEntity>()
        val paid = mutableListOf<PaidEntity>()
        val groups = s.groups.toList().mapIndexed { gi, g ->
            g.members.forEachIndexed { i, m -> members += MemberEntity(g.id, i, m.id, m.name) }
            g.expenses.toList().forEachIndexed { i, e ->
                expenses += GroupExpenseEntity(g.id, i, e.id, e.title, e.paidBy, e.amount, e.participants.joinToString(","))
            }
            g.paid.toList().forEachIndexed { i, t -> paid += PaidEntity(g.id, i, t.from, t.to, t.amount) }
            GroupEntity(g.id, gi, g.name)
        }
        return DbData(
            wallets = s.wallets.toList().mapIndexed { i, w -> WalletEntity(w.id, i, w.name, w.balance, iconKey(w.icon)) },
            txns = s.txns.toList().mapIndexed { i, t -> TxnEntity(t.id, i, t.title, t.categoryId, t.walletId, t.toWalletId, t.amount, t.type.name, t.day) },
            budgets = s.budgets.toList().mapIndexed { i, b -> BudgetEntity(b.categoryId, i, b.limit) },
            goals = s.goals.toList().mapIndexed { i, g -> GoalEntity(i, g.name, g.target, g.saved) },
            groups = groups, members = members, expenses = expenses, paid = paid,
        )
    }

    private fun apply(d: DbData) {
        val s = AppStore
        s.wallets.clear(); s.wallets.addAll(d.wallets.map { Wallet(it.id, it.name, it.balance, iconOf(it.iconKey)) })
        s.txns.clear(); s.txns.addAll(d.txns.map { Txn(it.id, it.title, it.categoryId, it.walletId, it.toWalletId, it.amount, TxType.valueOf(it.type), it.day) })
        s.budgets.clear(); s.budgets.addAll(d.budgets.map { Budget(it.categoryId, it.limitAmount) })
        s.goals.clear(); s.goals.addAll(d.goals.map { Goal(it.name, it.target, it.saved) })
        s.groups.clear()
        for (g in d.groups) {
            val group = Group(
                g.id, g.name,
                d.members.filter { it.groupId == g.id }.map { Member(it.id, it.name) },
                d.expenses.filter { it.groupId == g.id }.map { GroupExpense(it.id, it.title, it.paidBy, it.amount, it.participants.split(",").filter { p -> p.isNotEmpty() }) },
            )
            group.paid.addAll(d.paid.filter { it.groupId == g.id }.map { Transfer(it.fromId, it.toId, it.amount) })
            s.groups.add(group)
        }
        s.syncNextId()
    }
}
