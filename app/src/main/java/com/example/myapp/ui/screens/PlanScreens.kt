@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.myapp.ui.screens

import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import com.example.myapp.ui.IconBadge
import com.example.myapp.ui.SmallButton
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapp.data.AppStore
import com.example.myapp.data.Budget
import com.example.myapp.data.Route
import com.example.myapp.data.TxType
import com.example.myapp.data.vnd
import com.example.myapp.ui.AppButton
import com.example.myapp.ui.AppCard
import com.example.myapp.ui.AppChip
import com.example.myapp.ui.AppField
import com.example.myapp.ui.AppFab
import com.example.myapp.ui.AppProgress
import com.example.myapp.ui.BtnStyle
import com.example.myapp.ui.Divider
import com.example.myapp.ui.ListRow
import com.example.myapp.ui.Segmented
import com.example.myapp.ui.Tone
import com.example.myapp.ui.TopBar
import com.example.myapp.ui.theme.AppTheme
import com.example.myapp.ui.theme.AppType

@Composable
private fun SwitchRow(checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = AppTheme.colors
    Switch(
        checked = checked, onCheckedChange = onChange,
    )
}

// ---------------- S16 Kế hoạch ----------------
@Composable
fun PlanScreen() {
    val c = AppTheme.colors
    var seg by rememberSaveable { mutableIntStateOf(0) }
    var addBudget by remember { mutableStateOf(false) }
    var depositIdx by remember { mutableStateOf<Int?>(null) }
    var bCat by remember { mutableStateOf("health") }
    var bLimit by remember { mutableStateOf("") }
    var dep by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            TopBar("Kế hoạch", onBack = { AppStore.pop() })
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Segmented(listOf("Ngân sách", "Mục tiêu tiết kiệm"), seg) { seg = it }
                if (seg == 0) {
                    if (AppStore.budgets.isEmpty()) Text("Chưa có ngân sách. Bấm + để thêm.", style = AppType.body, color = c.textMuted)
                    AppCard { Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { for (b in AppStore.budgets) BudgetRow(b.categoryId, b.limit) } }
                    Text("Khi chi vượt 80% hạn mức, ứng dụng sẽ cảnh báo; vượt 100% sẽ báo đỏ.", style = AppType.body, color = c.textMuted, modifier = Modifier.padding(horizontal = 4.dp))
                } else {
                    AppCard(fill = c.container) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            IconBadge(Icons.Rounded.Savings, Tone.Primary)
                            Column(Modifier.weight(1f)) {
                                Text("Đã tiết kiệm", style = AppType.caption, color = c.textMuted)
                                Text(AppStore.goals.sumOf { it.saved }.vnd(), style = AppType.titleScreen, color = c.text)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Mục tiêu", style = AppType.caption, color = c.textMuted)
                                Text(AppStore.goals.sumOf { it.target }.vnd(), style = AppType.bodyBold, color = c.text)
                            }
                        }
                    }
                    AppStore.goals.forEachIndexed { i, g ->
                        val p = (g.saved.toFloat() / g.target).coerceIn(0f, 1f)
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                                    androidx.compose.foundation.Canvas(Modifier.size(64.dp)) {
                                        val sw = 6.dp.toPx()
                                        val tl = androidx.compose.ui.geometry.Offset(sw / 2, sw / 2)
                                        val sz = androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw)
                                        drawArc(c.primaryTint, 0f, 360f, false, tl, sz, style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
                                        drawArc(c.primary, -90f, 360f * p, false, tl, sz, style = androidx.compose.ui.graphics.drawscope.Stroke(sw, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                                    }
                                    Icon(Icons.Rounded.Flag, null, tint = c.primary)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(g.name, style = AppType.titleCard, color = c.text)
                                    Text("${g.saved.vnd()} / ${g.target.vnd()}", style = AppType.body, color = c.textMuted)
                                }
                                Text("${(g.saved * 100 / g.target)}%", style = AppType.titleScreen, color = c.primary)
                            }
                            Spacer(Modifier.height(12.dp))
                            SmallButton("Nạp tiền", { dep = ""; depositIdx = i }, Modifier.fillMaxWidth(), icon = Icons.Rounded.Add, fill = true)
                        }
                    }
                    AppCard(fill = c.container) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.Info, null, tint = c.textMuted, modifier = Modifier.size(20.dp))
                            Text("Tiền nạp vào mục tiêu được chuyển khỏi ví nhưng không tính là khoản chi trong báo cáo.", style = AppType.body, color = c.textMuted)
                        }
                    }
                }
            }
        }
        if (seg == 0) AppFab({ addBudget = true }, Modifier.align(Alignment.BottomEnd).padding(16.dp), label = "Thêm ngân sách")
    }
    if (addBudget) {
        val free = AppStore.categories.filter { it.type == TxType.EXPENSE && AppStore.budgets.none { b -> b.categoryId == it.id } }
        AlertDialog(
            onDismissRequest = { addBudget = false },
            title = { Text("Thêm ngân sách") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (free.isEmpty()) Text("Mọi danh mục đã có ngân sách.", style = AppType.body, color = c.textMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { free.forEach { AppChip(it.name, bCat == it.id) { bCat = it.id } } }
                    AppField("Hạn mức (đ)", bLimit, { bLimit = it.filter { ch -> ch.isDigit() }.take(12) }, keyboardType = KeyboardType.Number, placeholder = "2000000")
                }
            },
            confirmButton = {
                TextButton({
                    val v = bLimit.toLongOrNull() ?: 0L
                    if (v > 0 && free.any { it.id == bCat }) { AppStore.budgets.add(Budget(bCat, v)); bLimit = ""; addBudget = false }
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton({ addBudget = false }) { Text("Hủy") } },
        )
    }
    depositIdx?.let { i ->
        AlertDialog(
            onDismissRequest = { depositIdx = null },
            title = { Text("Nạp tiền: ${AppStore.goals[i].name}") },
            text = { AppField("Số tiền (đ)", dep, { dep = it.filter { ch -> ch.isDigit() }.take(12) }, keyboardType = KeyboardType.Number, placeholder = "500000") },
            confirmButton = {
                TextButton({
                    val v = dep.toLongOrNull() ?: 0L
                    if (v > 0) { AppStore.goals[i] = AppStore.goals[i].copy(saved = AppStore.goals[i].saved + v); depositIdx = null }
                }) { Text("Nạp") }
            },
            dismissButton = { TextButton({ depositIdx = null }) { Text("Hủy") } },
        )
    }
}

// ---------------- S18 Ví ----------------
@Composable
fun WalletsScreen() {
    val c = AppTheme.colors
    var adding by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var bal by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            TopBar("Ví và tài khoản", onBack = { AppStore.pop() })
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AppCard(fill = c.primaryDeep, radius = 28.dp, padding = 20.dp) {
                    Text("Tổng số dư", style = AppType.label, color = c.onDeep)
                    Text(AppStore.totalBalance.vnd(), style = AppType.amountL, color = c.onDeep)
                }
                AppCard(padding = 0.dp) {
                    AppStore.wallets.forEachIndexed { i, w ->
                        ListRow(w.icon, w.name, null, Tone.Info) { Text(w.balance.vnd(), style = AppType.bodyBold, color = c.text) }
                    }
                }
                AppButton("Chuyển tiền giữa các ví", { AppStore.push(Route.AddTxn(TxType.TRANSFER)) }, style = BtnStyle.Secondary)
            }
        }
        AppFab({ adding = true }, Modifier.align(Alignment.BottomEnd).padding(16.dp), "Thêm ví")
    }
    if (adding) {
        AlertDialog(
            onDismissRequest = { adding = false },
            title = { Text("Thêm ví") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppField("Tên ví", name, { name = it }, placeholder = "Ví dụ: ZaloPay")
                    AppField("Số dư ban đầu (đ)", bal, { bal = it.filter { ch -> ch.isDigit() }.take(12) }, keyboardType = KeyboardType.Number, placeholder = "0")
                }
            },
            confirmButton = {
                TextButton({
                    if (name.isNotBlank()) { AppStore.addWallet(name.trim(), bal.toLongOrNull() ?: 0L); name = ""; bal = ""; adding = false }
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton({ adding = false }) { Text("Hủy") } },
        )
    }
}

// ---------------- S19 Danh mục ----------------
@Composable
fun CategoriesScreen() {
    val c = AppTheme.colors
    var seg by rememberSaveable { mutableIntStateOf(0) }
    val type = if (seg == 0) TxType.EXPENSE else TxType.INCOME
    Column(Modifier.fillMaxSize().background(c.bg)) {
        TopBar("Danh mục", onBack = { AppStore.pop() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Segmented(listOf("Chi tiêu", "Thu nhập"), seg) { seg = it }
            AppCard(padding = 0.dp) {
                val list = AppStore.categories.filter { it.type == type }
                list.forEachIndexed { i, cat ->
                    ListRow(cat.icon, cat.name, if (type == TxType.EXPENSE) "Đã chi ${AppStore.spent(cat.id).vnd()} tháng này" else null, if (type == TxType.EXPENSE) Tone.Warning else Tone.Primary)
                }
            }
        }
    }
}

// ---------------- S20 Bảo mật ----------------
@Composable
fun SecurityScreen() {
    val c = AppTheme.colors
    Column(Modifier.fillMaxSize().background(c.bg)) {
        TopBar("Bảo mật", onBack = { AppStore.pop() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppCard(padding = 0.dp) {
                ListRow(Icons.Rounded.Lock, "Khóa ứng dụng bằng mã PIN", "Hỏi mã PIN mỗi khi mở ứng dụng", Tone.Plain) { SwitchRow(AppStore.pinEnabled) { AppStore.pinEnabled = it; if (!it) AppStore.biometricEnabled = false } }
                ListRow(Icons.Rounded.Fingerprint, "Mở khóa bằng vân tay", if (AppStore.pinEnabled) "Dùng sinh trắc học thay cho PIN" else "Bật mã PIN trước", Tone.Plain) {
                    SwitchRow(AppStore.biometricEnabled) { if (AppStore.pinEnabled) AppStore.biometricEnabled = it }
                }
            }
            AppButton("Xem thử màn hình mở khóa", { AppStore.push(Route.Lock) }, style = BtnStyle.Secondary, icon = Icons.Rounded.Lock)
            Text("Dữ liệu tài chính được lưu trên thiết bị và chỉ đồng bộ khi bạn đã đăng nhập.", style = AppType.body, color = c.textMuted)
        }
    }
}
