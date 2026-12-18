package com.example.myapp

import com.example.myapp.data.BackupCodec
import com.example.myapp.data.BackupCounts
import com.example.myapp.data.BackupException
import com.example.myapp.data.BackupInfo
import com.example.myapp.data.BackupItem
import com.example.myapp.data.BackupPayload
import com.example.myapp.data.BackupRepository
import com.example.myapp.data.Budget
import com.example.myapp.data.Category
import com.example.myapp.data.FinanceRepository
import com.example.myapp.data.Goal
import com.example.myapp.data.Group
import com.example.myapp.data.Member
import com.example.myapp.data.Session
import com.example.myapp.data.TxType
import com.example.myapp.data.Txn
import com.example.myapp.data.Wallet
import com.example.myapp.domain.FinanceData
import com.example.myapp.ui.viewmodel.BackupTask
import com.example.myapp.ui.viewmodel.BackupViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

private val sample = FinanceData(
    wallets = listOf(
        Wallet("cash", "Tiền mặt", 1_500_000, "cash"),
        Wallet("w101", "Vietcombank", 9_000_000, "bank"),
    ),
    txns = listOf(
        Txn(103, "Chuyển ví", "transfer", "w101", "cash", 500_000, TxType.TRANSFER, 20261216),
        Txn(102, "Lương", "salary", "w101", null, 12_000_000, TxType.INCOME, 20261215),
        Txn(101, "Phở", "food", "cash", null, 50_000, TxType.EXPENSE, 20261214),
    ),
    budgets = listOf(Budget("food", 3_000_000), Budget("transport", 1_000_000)),
    goals = listOf(Goal("Du lịch", 20_000_000, 7_500_000), Goal("Laptop", 25_000_000, 0)),
    categories = listOf(
        Category("food", "Ăn uống", TxType.EXPENSE, "restaurant", 0xFFFF9800, 0),
        Category("salary", "Lương", TxType.INCOME, "work", 0xFF4CAF50, 1),
        Category("c/custom", "Có ký tự / lạ", TxType.EXPENSE, "category", 0xFF123456, 2),
    ),
)

private fun item(vararg fields: Pair<String, Any?>) = BackupItem(mapOf(*fields))

class BackupCodecTest {
    @Test fun roundTripKeepsEverythingInOrder() {
        assertEquals(sample, BackupCodec.decode(BackupCodec.encode(sample)))
    }

    @Test fun emptyDataRoundTrips() {
        assertEquals(FinanceData(), BackupCodec.decode(BackupCodec.encode(FinanceData())))
    }

    @Test fun sharedGroupsAreNotBackedUp() {
        val withGroup = sample.copy(groups = listOf(Group("g1", "Nhóm", listOf(Member("m1", "An")))))
        assertEquals(sample, BackupCodec.decode(BackupCodec.encode(withGroup)))
    }

    @Test fun orderComesFromPosNotFromArrivalOrder() {
        // Firestore trả tài liệu theo khóa, không theo thứ tự đã ghi.
        val p = BackupCodec.encode(sample)
        val shuffled = BackupPayload(
            p.wallets.reversed(), p.txns.reversed(), p.budgets.reversed(), p.goals.reversed(), p.categories.reversed(),
        )
        assertEquals(sample, BackupCodec.decode(shuffled))
    }

    @Test fun countsMatchPayload() {
        assertEquals(BackupCounts(2, 3, 2, 2, 3), BackupCodec.encode(sample).counts)
        assertEquals(12, BackupCodec.encode(sample).counts.total)
    }

    @Test fun firestoreNumbersAsInt_orLong_areAccepted() {
        // Firestore trả số nguyên dạng Long; test dùng Int để chắc chắn đọc được cả hai.
        val p = BackupPayload(
            wallets = listOf(item("pos" to 0, "id" to "cash", "name" to "Tiền mặt", "balance" to 100, "iconKey" to "cash")),
        )
        assertEquals(100L, BackupCodec.decode(p).wallets.single().balance)
    }

    @Test fun missingFieldIsRejected() {
        val p = BackupPayload(wallets = listOf(item("pos" to 0, "id" to "cash", "name" to "Tiền mặt", "iconKey" to "cash")))
        try {
            BackupCodec.decode(p)
            fail("phải báo thiếu trường balance")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("balance"))
        }
    }

    @Test fun wrongTypeIsRejected() {
        val p = BackupPayload(budgets = listOf(item("pos" to 0, "categoryId" to "food", "limit" to "nhiều")))
        try {
            BackupCodec.decode(p)
            fail("phải báo sai kiểu trường limit")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("limit"))
        }
    }

    @Test fun unknownTransactionTypeIsRejected() {
        val bad = BackupCodec.encode(sample).txns.first().fields + ("type" to "KHONG_CO")
        try {
            BackupCodec.decode(BackupPayload(txns = listOf(BackupItem(bad))))
            fail("phải từ chối loại giao dịch lạ")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("type"))
        }
    }

    @Test fun dayOutOfIntRangeIsRejected() {
        val bad = BackupCodec.encode(sample).txns.first().fields + ("day" to 99_999_999_999L)
        try {
            BackupCodec.decode(BackupPayload(txns = listOf(BackupItem(bad))))
            fail("phải từ chối ngày ngoài phạm vi Int")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("day"))
        }
    }
}

private class BackupFakeFinance(initial: FinanceData = sample) : FinanceRepository {
    override val data = MutableStateFlow(initial)
    override fun update(change: (FinanceData) -> FinanceData) = data.update(change)
    override suspend fun openUser(session: Session) = Unit
    override suspend fun closeUser() = Unit
}

private class BackupFakeRepo : BackupRepository {
    var stored: FinanceData? = null
    var info: BackupInfo? = null
    var failWith: String? = null
    var gate: CompletableDeferred<Unit>? = null
    var backups = 0
    var restores = 0

    override suspend fun latest(): Result<BackupInfo?> =
        failWith?.let { Result.failure(BackupException(it)) } ?: Result.success(info)

    override suspend fun backup(data: FinanceData): Result<BackupInfo> {
        gate?.await()
        failWith?.let { return Result.failure(BackupException(it)) }
        backups++
        stored = data
        val i = BackupInfo("b$backups", 1_000L * backups, BackupCodec.encode(data).counts)
        info = i
        return Result.success(i)
    }

    override suspend fun restore(): Result<FinanceData> {
        failWith?.let { return Result.failure(BackupException(it)) }
        restores++
        return stored?.let { Result.success(it) } ?: Result.failure(BackupException("Chưa có bản sao lưu nào."))
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BackupViewModelTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun opensWithLatestBackupInfo() {
        val backup = BackupFakeRepo().apply { info = BackupInfo("b0", 5, BackupCounts(1, 2, 3, 4, 5)) }
        val vm = BackupViewModel(BackupFakeFinance(), backup)
        assertEquals("b0", vm.info?.id)
        assertTrue(vm.checked)
        assertNull(vm.task)
    }

    @Test fun noBackupYetIsNotAnError() {
        val vm = BackupViewModel(BackupFakeFinance(), BackupFakeRepo())
        assertNull(vm.info)
        assertTrue(vm.checked)
        assertNull(vm.error)
    }

    @Test fun backupNowSendsCurrentData() {
        val finance = BackupFakeFinance()
        val backup = BackupFakeRepo()
        val vm = BackupViewModel(finance, backup)
        vm.backupNow()
        assertEquals(sample, backup.stored)
        assertNotNull(vm.info)
        assertNotNull(vm.message)
        assertNull(vm.error)
        assertNull(vm.task)
    }

    @Test fun backupFailureShowsMessageAndKeepsOldInfo() {
        val backup = BackupFakeRepo().apply { info = BackupInfo("old", 5, BackupCounts()) }
        val vm = BackupViewModel(BackupFakeFinance(), backup)
        backup.failWith = "Không kết nối được máy chủ."
        vm.backupNow()
        assertEquals("Không kết nối được máy chủ.", vm.error)
        assertEquals("old", vm.info?.id)
        assertNull(vm.message)
        assertNull(vm.task)
    }

    @Test fun restoreNeedsConfirmationAndABackup() {
        val finance = BackupFakeFinance()
        val backup = BackupFakeRepo()
        val vm = BackupViewModel(finance, backup)
        vm.askRestore() // chưa có bản sao lưu
        assertFalse(vm.confirmingRestore)

        vm.backupNow()
        finance.update { it.copy(wallets = emptyList()) }
        vm.askRestore()
        assertTrue(vm.confirmingRestore)
        assertEquals(0, backup.restores) // chưa xác nhận thì chưa đọc cloud, chưa ghi đè gì

        vm.cancelRestore()
        assertFalse(vm.confirmingRestore)
        assertTrue(finance.data.value.wallets.isEmpty())
    }

    @Test fun confirmedRestoreReplacesLocalDataButKeepsGroups() {
        val finance = BackupFakeFinance()
        val backup = BackupFakeRepo()
        val vm = BackupViewModel(finance, backup)
        vm.backupNow()

        val group = Group("g1", "Nhóm", listOf(Member("m1", "An")))
        finance.update { FinanceData(groups = listOf(group)) } // máy bị mất dữ liệu cá nhân
        vm.askRestore()
        vm.confirmRestore()

        assertEquals(sample.copy(groups = listOf(group)), finance.data.value)
        assertNotNull(vm.message)
        assertNull(vm.error)
    }

    @Test fun failedRestoreLeavesLocalDataUntouched() {
        val finance = BackupFakeFinance()
        val backup = BackupFakeRepo()
        val vm = BackupViewModel(finance, backup)
        vm.backupNow()
        finance.update { it.copy(txns = emptyList()) }
        backup.failWith = "Bản sao lưu không đầy đủ (txns: 1/3)."

        vm.askRestore()
        vm.confirmRestore()

        assertEquals("Bản sao lưu không đầy đủ (txns: 1/3).", vm.error)
        assertTrue(finance.data.value.txns.isEmpty())
    }

    @Test fun onlyOneTaskAtATime() {
        val backup = BackupFakeRepo().apply { gate = CompletableDeferred() }
        val vm = BackupViewModel(BackupFakeFinance(), backup)
        vm.backupNow()
        assertEquals(BackupTask.Backup, vm.task)

        vm.backupNow() // bị bỏ qua vì đang chạy
        vm.askRestore()
        assertFalse(vm.confirmingRestore)

        backup.gate!!.complete(Unit)
        assertNull(vm.task)
        assertEquals(1, backup.backups)
    }
}
