package com.example.myapp.data

import android.content.Context
import android.util.Log
import com.example.myapp.data.db.DataDao
import com.example.myapp.data.db.DataDatabase
import com.example.myapp.domain.FinanceData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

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
    private val state = MutableStateFlow(FinanceData())
    override val data = state.asStateFlow()
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    /** Đồng bộ các thao tác với database **/
    private val dbMutex = Mutex()

    /** Bảo vệ việc thay đổi trạng thái trong RAM **/
    private val stateLock = Any()

    /** DAO của tài khoản đang đăng nhập **/
    private var currentDao: DataDao? = null

    /** Dữ liệu gần nhất đã ghi thành công **/
    private var lastSaved: FinanceData? = null

    override fun update(change: (FinanceData) -> FinanceData) {
        val dao = synchronized(stateLock) {
            val activeDao = currentDao ?: return
            state.value = change(state.value)
            activeDao
        }

        scope.launch {
            try {
                dbMutex.withLock {
                    if (currentDao === dao) {
                        saveIfChanged(dao, state.value)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "FinanceRepository",
                    "Không thể lưu dữ liệu",
                    e
                )
            }
        }
    }

    private suspend fun saveIfChanged(
        dao: DataDao,
        snapshot: FinanceData
    ) {
        if (snapshot == lastSaved) return

        dao.replaceAll(snapshot.toDb())

        lastSaved = snapshot
    }

    override suspend fun openUser(
        email: String
    ) = withContext(Dispatchers.IO) {

        dbMutex.withLock {
            flushAndClear()

            val dao = DataDatabase
                .forUser(context, email)
                .dao()

            val saved = dao.load()

            val userData = if (
                saved.wallets.isEmpty() &&
                saved.txns.isEmpty() &&
                saved.budgets.isEmpty() &&
                saved.goals.isEmpty() &&
                saved.groups.isEmpty() &&
                saved.members.isEmpty() &&
                saved.expenses.isEmpty() &&
                saved.paid.isEmpty()
            ) {
                val initialData = createInitialData()

                dao.replaceAll(initialData.toDb())

                initialData
            } else {
                saved.toModel()
            }

            synchronized(stateLock) {
                currentDao = dao
                lastSaved = userData
                state.value = userData
            }
        }
    }

    override suspend fun closeUser() {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                flushAndClear()
            }
        }
    }

    private suspend fun flushAndClear() {

        val dao = currentDao ?: return

        while (true) {
            val snapshot = state.value

            saveIfChanged(dao, snapshot)

            synchronized(stateLock) {
                if (state.value === snapshot) {

                    currentDao = null
                    lastSaved = null

                    state.value = FinanceData()

                    return
                }
            }
        }
    }
}
