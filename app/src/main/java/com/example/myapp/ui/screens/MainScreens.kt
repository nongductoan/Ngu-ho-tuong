package com.example.myapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapp.data.AppStore
import com.example.myapp.data.Auth
import com.example.myapp.data.Route
import com.example.myapp.data.TxType
import com.example.myapp.data.Txn
import com.example.myapp.data.vnd
import com.example.myapp.data.vndSigned
import com.example.myapp.ui.AppButton
import com.example.myapp.ui.AppCard
import com.example.myapp.ui.AppChip
import com.example.myapp.ui.AppFab
import com.example.myapp.ui.AppIconButton
import com.example.myapp.ui.AppProgress
import com.example.myapp.ui.BtnStyle
import com.example.myapp.ui.IconBadge
import com.example.myapp.ui.ListRow
import com.example.myapp.ui.SectionHeader
import com.example.myapp.ui.Segmented
import com.example.myapp.ui.Tone
import com.example.myapp.ui.TopBar
import com.example.myapp.ui.TxnRow
import com.example.myapp.ui.theme.AppTheme
import com.example.myapp.ui.theme.AppType
import kotlinx.coroutines.launch

private data class NavTab(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    NavTab("Tổng quan", Icons.Outlined.Home, Icons.Rounded.Home),
    NavTab("Báo cáo", Icons.Outlined.BarChart, Icons.Rounded.BarChart),
    NavTab("Giao dịch", Icons.AutoMirrored.Rounded.ReceiptLong, Icons.AutoMirrored.Rounded.ReceiptLong),
    NavTab("Nhóm", Icons.Outlined.Group, Icons.Rounded.Group),
    NavTab("Tài khoản", Icons.Outlined.Person, Icons.Rounded.Person),
)

@Composable
fun MainScreen() {
    val c = AppTheme.colors
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Box(Modifier.weight(1f)) {
            when (AppStore.tab) {
                0 -> OverviewScreen()
                1 -> ReportScreen()
                2 -> TransactionsScreen()
                3 -> GroupsScreen()
                else -> AccountScreen()
            }
            val fabMod = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            when (AppStore.tab) {
                0 -> AppFab({ AppStore.push(Route.AddTxn()) }, fabMod, label = "Thêm giao dịch")
                2 -> AppFab({ AppStore.push(Route.AddTxn()) }, fabMod, "Thêm giao dịch")
                3 -> AppFab({ AppStore.push(Route.AddGroup) }, fabMod, label = "Tạo nhóm", icon = Icons.Rounded.GroupAdd)
            }
        }
        NavigationBar(containerColor = c.container, tonalElevation = 0.dp) {
            tabs.forEachIndexed { i, t ->
                val on = AppStore.tab == i
                NavigationBarItem(
                    selected = on,
                    onClick = { AppStore.tab = i },
                    icon = { Icon(if (on) t.selectedIcon else t.icon, null) },
                    label = { Text(t.label, style = AppType.labelMedium, maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.onTint, selectedTextColor = c.text, indicatorColor = c.primaryTint,
                        unselectedIconColor = c.textMuted, unselectedTextColor = c.textMuted,
                    ),
                )
            }
        }
    }
}

// ---------------- S06 Tổng quan ----------------
@Composable
fun OverviewScreen() {
    val c = AppTheme.colors
    val hide = AppStore.hideBalance
    Column(Modifier.fillMaxSize()) {
        // Top app bar: avatar + lời chào + tìm kiếm + thông báo
        Row(
            Modifier.fillMaxWidth().height(64.dp).padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(c.tertiaryContainer), contentAlignment = Alignment.Center) {
                Text(Auth.name.take(1).uppercase(), style = AppType.titleCard, color = c.onTertiaryContainer)
            }
            Column(Modifier.weight(1f)) {
                Text("Thứ Hai, 07/12/2026", style = AppType.label, color = c.textMuted)
                Text("Xin chào, ${Auth.firstName}", style = AppType.titleCard, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row {
                AppIconButton(Icons.Rounded.Search, "Tìm giao dịch", { AppStore.tab = 2 })
                AppIconButton(Icons.Rounded.Notifications, "Thông báo", {})
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Thẻ số dư (primaryContainer, bo 28)
            AppCard(fill = c.primaryDeep, radius = 28.dp, padding = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tổng số dư · ${AppStore.wallets.size} ví", style = AppType.labelLarge, color = c.onDeep, modifier = Modifier.weight(1f))
                    AppIconButton(
                        if (hide) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        if (hide) "Hiện số dư" else "Ẩn số dư",
                        { AppStore.hideBalance = !hide }, tint = c.onDeep,
                    )
                }
                Text(if (hide) "••••••••" else AppStore.totalBalance.vnd(), style = AppType.amountL, color = c.onDeep)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStat(Icons.Rounded.SouthWest, "Thu tháng 12", if (hide) "••••" else AppStore.monthIncome.vndSigned(true), Tone.Primary, c.primary, Modifier.weight(1f))
                    MiniStat(Icons.Rounded.NorthEast, "Chi tháng 12", if (hide) "••••" else AppStore.monthExpense.vndSigned(false), Tone.Expense, c.expense, Modifier.weight(1f))
                }
            }
            // Thao tác nhanh
            Row(Modifier.fillMaxWidth()) {
                QuickAction(Icons.Rounded.NorthEast, "Thêm chi", Modifier.weight(1f)) { AppStore.push(Route.AddTxn(TxType.EXPENSE)) }
                QuickAction(Icons.Rounded.SouthWest, "Thêm thu", Modifier.weight(1f)) { AppStore.push(Route.AddTxn(TxType.INCOME)) }
                QuickAction(Icons.Rounded.SwapHoriz, "Chuyển ví", Modifier.weight(1f)) { AppStore.push(Route.AddTxn(TxType.TRANSFER)) }
                QuickAction(Icons.Rounded.DocumentScanner, "Quét hóa đơn", Modifier.weight(1f)) { AppStore.push(Route.Scan) }
            }
            // Ví
            Column {
                SectionHeader("Ví của tôi", "Quản lý") { AppStore.push(Route.Wallets) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (w in AppStore.wallets.take(3)) {
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(c.card).clickable { AppStore.push(Route.Wallets) }.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            IconBadge(w.icon, Tone.Info, 32.dp)
                            Column {
                                Text(w.name, style = AppType.label, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(if (hide) "••••" else w.balance.vnd().removeSuffix(" đ"), style = AppType.bodyBold, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
            // Ngân sách
            Column {
                SectionHeader("Ngân sách tháng 12", "Xem tất cả") { AppStore.push(Route.Plan) }
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        for (b in AppStore.budgets) BudgetRow(b.categoryId, b.limit)
                    }
                }
            }
            // Gần đây
            Column {
                SectionHeader("Giao dịch gần đây", "Xem tất cả") { AppStore.tab = 2 }
                AppCard(padding = 0.dp) {
                    Spacer(Modifier.height(8.dp))
                    AppStore.txns.sortedWith(compareByDescending<Txn> { it.day }.thenByDescending { it.id }).take(3).forEach { TxnRow(it) }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun MiniStat(icon: ImageVector, label: String, value: String, tone: Tone, valueColor: Color, modifier: Modifier) {
    val c = AppTheme.colors
    Row(
        modifier.clip(RoundedCornerShape(16.dp)).background(c.containerLowest).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, tone, 32.dp)
        Column {
            Text(label, style = AppType.caption, color = c.textMuted, maxLines = 1)
            Text(value, style = AppType.bodyBold, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    val c = AppTheme.colors
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(width = 64.dp, height = 56.dp).clip(RoundedCornerShape(16.dp)).background(c.primaryTint), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = c.onTint)
        }
        Text(label, style = AppType.labelMedium, color = c.text, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
fun BudgetRow(categoryId: String, limit: Long) {
    val c = AppTheme.colors
    val used = AppStore.spent(categoryId)
    val ratio = used.toFloat() / limit
    val pct = (ratio * 100).toInt()
    val (tone, statusColor, status) = when {
        used > limit -> Triple(Tone.Expense, c.expense, "Vượt ${(used - limit).vnd()}")
        ratio >= 0.8f -> Triple(Tone.Warning, c.warningBar, "Đã dùng $pct%")
        else -> Triple(Tone.Info, c.textMuted, "Còn ${(limit - used).vnd()}")
    }
    val cat = AppStore.category(categoryId)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconBadge(cat.icon, tone)
            Column(Modifier.weight(1f)) {
                Text(cat.name, style = AppType.bodyBold, color = c.text)
                Text("${used.vnd().removeSuffix(" đ")} / ${limit.vnd()}", style = AppType.label, color = c.textMuted, maxLines = 1)
            }
            Text(status, style = AppType.labelMedium, color = statusColor)
        }
        AppProgress(ratio)
    }
}

// ---------------- S07 Báo cáo ----------------
@Composable
fun ReportScreen() {
    val c = AppTheme.colors
    var period by rememberSaveable { mutableIntStateOf(1) }
    val parts = AppStore.expenseByCategory()
    val total = AppStore.monthExpense
    val palette = listOf(c.primary, c.tertiary, c.warningBar, c.secondary, c.expense, c.outlineStrong)
    Column(Modifier.fillMaxSize()) {
        TopBar("Báo cáo", actions = { AppIconButton(Icons.Rounded.Download, "Xuất báo cáo", {}) })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Segmented(listOf("Tuần", "Tháng", "Năm", "Tùy chọn"), period) { period = it }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppIconButton(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Kỳ trước", {})
                Text("Tháng 12/2026", style = AppType.titleCard, color = c.text, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                AppIconButton(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Kỳ sau", {})
            }
            AppCard(fill = c.container) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("Thu", style = AppType.label, color = c.textMuted); Text(AppStore.monthIncome.vndSigned(true), style = AppType.bodyBold, color = c.primary) }
                    Column { Text("Chi", style = AppType.label, color = c.textMuted); Text(total.vndSigned(false), style = AppType.bodyBold, color = c.expense) }
                    Column(horizontalAlignment = Alignment.End) { Text("Còn lại", style = AppType.label, color = c.textMuted); Text((AppStore.monthIncome - total).vnd(), style = AppType.bodyBold, color = c.text) }
                }
            }
            AppCard {
                Text("Chi theo danh mục", style = AppType.titleCard, color = c.text)
                Spacer(Modifier.height(16.dp))
                Box(Modifier.size(180.dp).align(Alignment.CenterHorizontally), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(180.dp)) {
                        val sw = 22.dp.toPx()
                        var start = -90f
                        parts.forEachIndexed { i, (_, v) ->
                            val sweep = 360f * v / total
                            drawArc(
                                palette[i % palette.size], start + 1f, (sweep - 2f).coerceAtLeast(0.5f), false,
                                topLeft = Offset(sw / 2, sw / 2), size = Size(size.width - sw, size.height - sw), style = Stroke(sw),
                            )
                            start += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Tổng chi", style = AppType.label, color = c.textMuted)
                        Text("%.2f tr".format(total / 1_000_000.0).replace('.', ','), style = AppType.titleScreen, color = c.text)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    parts.forEachIndexed { i, (cat, v) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(palette[i % palette.size]))
                            Text(cat.name, style = AppType.body, color = c.text, modifier = Modifier.weight(1f))
                            Text(v.vnd(), style = AppType.body, color = c.textMuted)
                            Text("${(v * 100 / total)}%", style = AppType.bodyBold, color = c.text, textAlign = TextAlign.End, modifier = Modifier.width(40.dp))
                        }
                    }
                }
            }
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Chi 6 tháng gần nhất", style = AppType.titleCard, color = c.text, modifier = Modifier.weight(1f))
                    Text("triệu đồng", style = AppType.labelMedium, color = c.textMuted)
                }
                Spacer(Modifier.height(12.dp))
                val months = listOf("T7" to 6.2, "T8" to 7.9, "T9" to 6.6, "T10" to 8.1, "T11" to 7.42, "T12" to total / 1_000_000.0)
                val max = months.maxOf { it.second }
                Row(Modifier.fillMaxWidth().height(170.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                    for ((m, v) in months) {
                        val on = m == "T12"
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("%.1f".format(v).replace('.', ','), style = AppType.caption, color = if (on) c.text else c.textMuted)
                            Box(Modifier.width(28.dp).height((v / max * 120).dp).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 6.dp, bottomEnd = 6.dp)).background(if (on) c.primary else c.primaryTint))
                            Text(m, style = AppType.labelMedium, color = if (on) c.text else c.textMuted)
                        }
                    }
                }
            }
            val diff = Math.round((AppStore.prevMonthExpense - total) * 100.0 / AppStore.prevMonthExpense)
            AppCard(fill = c.tertiaryContainer) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = c.onTertiaryContainer)
                    Text(
                        "Chi tháng này ${if (diff >= 0) "giảm" else "tăng"} ${kotlin.math.abs(diff)}% so với tháng 11 (${AppStore.prevMonthExpense.vnd()}).",
                        style = AppType.body, color = c.onTertiaryContainer,
                    )
                }
            }
        }
    }
}

// ---------------- S08 Giao dịch ----------------
@Composable
fun TransactionsScreen() {
    val c = AppTheme.colors
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<Txn?>(null) }
    val list = AppStore.txns
        .filter { filter == 0 || (filter == 1 && it.type == TxType.EXPENSE) || (filter == 2 && it.type == TxType.INCOME) || (filter == 3 && it.type == TxType.TRANSFER) }
        .filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
        .sortedWith(compareByDescending<Txn> { it.day }.thenByDescending { it.id })
    Column(Modifier.fillMaxSize()) {
        TopBar("Giao dịch")
        // Search bar M3
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth().height(56.dp).clip(CircleShape).background(c.containerHigh).padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(Icons.Rounded.Search, null, tint = c.textMuted)
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text("Tìm giao dịch", style = AppType.bodyStrong, color = c.textMuted)
                BasicTextField(
                    query, { query = it }, singleLine = true,
                    textStyle = AppType.bodyStrong.copy(color = c.text), cursorBrush = SolidColor(c.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) AppIconButton(Icons.Rounded.Close, "Xóa tìm kiếm", { query = "" }) else Spacer(Modifier.width(12.dp))
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Tất cả", "Chi tiêu", "Thu nhập", "Chuyển ví").forEachIndexed { i, s -> AppChip(s, filter == i) { filter = i } }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AppCard(fill = c.container, padding = 12.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Tháng 12 · ${AppStore.txns.size} giao dịch", style = AppType.caption, color = c.textMuted)
                        Text("Còn lại ${(AppStore.monthIncome - AppStore.monthExpense).vnd()}", style = AppType.bodyBold, color = c.text)
                    }
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 16.dp)) { Text("Thu", style = AppType.caption, color = c.textMuted); Text(AppStore.monthIncome.vndSigned(true), style = AppType.bodyBold, color = c.primary) }
                    Column(horizontalAlignment = Alignment.End) { Text("Chi", style = AppType.caption, color = c.textMuted); Text(AppStore.monthExpense.vndSigned(false), style = AppType.bodyBold, color = c.expense) }
                }
            }
            if (list.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ReceiptLong, null, tint = c.outlineStrong, modifier = Modifier.size(48.dp))
                    Text("Chưa có giao dịch phù hợp", style = AppType.titleCard, color = c.text)
                    Text("Thử đổi bộ lọc hoặc thêm giao dịch mới.", style = AppType.body, color = c.textMuted)
                }
            }
            list.groupBy { it.day }.forEach { (day, items) ->
                Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 4.dp)) {
                    Text(AppStore.dayLabel(day), style = AppType.bodyBold, color = c.primary, modifier = Modifier.weight(1f))
                    val sum = items.sumOf { if (it.type == TxType.INCOME) it.amount else if (it.type == TxType.EXPENSE) -it.amount else 0L }
                    Text(if (sum >= 0) sum.vndSigned(true) else (-sum).vndSigned(false), style = AppType.labelMedium, color = c.textMuted)
                }
                AppCard(padding = 0.dp) {
                    items.forEach { t -> TxnRow(t) { toDelete = t } }
                }
            }
        }
    }
    toDelete?.let { t ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            icon = { Icon(Icons.Rounded.Delete, null) },
            title = { Text("Xóa giao dịch?") },
            text = { Text("“${t.title} · ${t.amount.vnd()}” sẽ bị xóa và số dư ví ${AppStore.wallet(t.walletId).name} được hoàn lại. Không thể hoàn tác thao tác này.") },
            confirmButton = { TextButton({ AppStore.deleteTxn(t); toDelete = null }) { Text("Xóa", color = c.expense) } },
            dismissButton = { TextButton({ toDelete = null }) { Text("Hủy") } },
        )
    }
}

// ---------------- S17 Tài khoản ----------------
@Composable
fun AccountScreen() {
    val c = AppTheme.colors
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val dark = AppStore.darkMode ?: androidx.compose.foundation.isSystemInDarkTheme()
    val chev: @Composable () -> Unit = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.textMuted) }
    Column(Modifier.fillMaxSize()) {
        TopBar("Tài khoản")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppCard(fill = c.primaryDeep) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(Modifier.size(56.dp).clip(CircleShape).background(c.primary), contentAlignment = Alignment.Center) {
                        Text(Auth.name.take(1).uppercase(), style = AppType.titleScreen, color = c.onPrimary)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(Auth.name, style = AppType.titleScreen, color = c.onDeep, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(Auth.email, style = AppType.body, color = c.onDeep, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Row(
                Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp).height(32.dp).clip(RoundedCornerShape(8.dp)).background(c.containerHigh).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.CloudDone, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
                Text("Đã đồng bộ lúc 09:41", style = AppType.labelLarge, color = c.textMuted)
            }
            Text("Tài chính", style = AppType.labelMedium, color = c.primary, modifier = Modifier.padding(start = 16.dp, top = 8.dp))
            AppCard(padding = 0.dp) {
                ListRow(Icons.Rounded.AccountBalanceWallet, "Ví và tài khoản", "${AppStore.wallets.size} ví · ${AppStore.totalBalance.vnd()}", Tone.Plain, { AppStore.push(Route.Wallets) }, chev)
                ListRow(Icons.Rounded.Category, "Danh mục", "${AppStore.categories.size} danh mục", Tone.Plain, { AppStore.push(Route.Categories) }, chev)
                ListRow(Icons.Rounded.Savings, "Kế hoạch", "Ngân sách và mục tiêu", Tone.Plain, { AppStore.push(Route.Plan) }, chev)
            }
            Text("Bảo mật và hiển thị", style = AppType.labelMedium, color = c.primary, modifier = Modifier.padding(start = 16.dp, top = 8.dp))
            AppCard(padding = 0.dp) {
                ListRow(Icons.Rounded.DarkMode, "Giao diện tối", if (AppStore.darkMode == null) "Theo hệ thống" else if (dark) "Đang bật" else "Đang tắt", Tone.Plain, { AppStore.darkMode = !dark }) {
                    Switch(checked = dark, onCheckedChange = { AppStore.darkMode = it })
                }
                ListRow(Icons.Rounded.Lock, "Bảo mật", if (AppStore.pinEnabled) "Đã bật mã PIN" else "Chưa bật mã PIN", Tone.Plain, { AppStore.push(Route.Security) }, chev)
            }
            Spacer(Modifier.height(8.dp))
            AppButton("Đăng xuất", { scope.launch { Auth.logout(); AppStore.reset(Route.Login) } }, style = BtnStyle.Danger, icon = Icons.AutoMirrored.Rounded.Logout)
        }
    }
}
