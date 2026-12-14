package com.example.myapp.data

import android.content.Context
import com.example.myapp.data.db.AppDatabase
import com.example.myapp.data.db.DataDatabase
import com.example.myapp.data.db.DbData
import com.example.myapp.domain.FinanceData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Nguồn dữ liệu duy nhất cho các ViewModel. */
interface FinanceRepository {
    val data: StateFlow<FinanceData>
    fun update(change: (FinanceData) -> FinanceData)

    /** Nạp dữ liệu của [email] và ghi lại mọi thay đổi vào database riêng của người đó. */
    suspend fun openUser(email: String)

    /** Ngừng ghi và đưa về dữ liệu mẫu để không lộ dữ liệu của người trước. */
    suspend fun closeUser()
}

class RoomFinanceRepository(private val context: Context) : FinanceRepository {
    private val state = MutableStateFlow(SampleData)
    override val data = state.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    override fun update(change: (FinanceData) -> FinanceData) = state.update(change)

    override suspend fun openUser(email: String) = withContext(Dispatchers.IO) {
        closeUser()
        val dao = DataDatabase.forUser(context, email).dao()
        var saved = dao.load()
        if (saved.wallets.isEmpty()) {
            // Dữ liệu cũ (trước khi tách theo user) chuyển cho tài khoản đầu tiên đăng nhập.
            val legacy = AppDatabase.get(context).dao()
            val old = legacy.load()
            if (old.wallets.isNotEmpty()) {
                saved = old
                legacy.replaceAll(DbData(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()))
            }
        }
        state.value = if (saved.wallets.isNotEmpty()) saved.toModel() else SampleData
        job = scope.launch { state.collectLatest { dao.replaceAll(it.toDb()) } }
    }

    override suspend fun closeUser() {
        job?.cancelAndJoin()
        job = null
        state.value = SampleData
    }
}
