@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.myapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapp.ui.navigation.LocalNav
import com.example.myapp.ui.navigation.Route
import com.example.myapp.ui.viewmodel.appViewModel
import com.example.myapp.ui.icon
import com.example.myapp.ui.viewmodel.AddTxnViewModel
import com.example.myapp.ui.viewmodel.ConfirmOcrViewModel
import com.example.myapp.data.TxType
import com.example.myapp.data.vnd
import com.example.myapp.ui.AppButton
import com.example.myapp.ui.AppCard
import com.example.myapp.ui.AppChip
import com.example.myapp.ui.AppField
import com.example.myapp.ui.AppIconButton
import com.example.myapp.ui.BtnStyle
import com.example.myapp.ui.Divider
import com.example.myapp.ui.Segmented
import com.example.myapp.ui.TopBar
import com.example.myapp.ui.theme.AppTheme
import com.example.myapp.ui.theme.AppType

private fun grouped(s: String): String = if (s.isEmpty()) "" else s.toLong().vnd().removeSuffix(" đ")

// ---------------- S09 Thêm giao dịch ----------------
@Composable
fun AddTxnScreen(initial: TxType) {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val vm = appViewModel { AddTxnViewModel(finance, initial) }
    val data by vm.data.collectAsStateWithLifecycle()
    val t = vm.type

    Column(Modifier.fillMaxSize().background(c.surface)) {
        TopBar("Giao dịch mới", onBack = { nav.pop() }, navIcon = Icons.Rounded.Close, actions = {
            AppIconButton(Icons.Rounded.DocumentScanner, "Quét hóa đơn", { nav.push(Route.Scan) })
        })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Segmented(TxType.entries.map { it.label }, t.ordinal) { vm.onType(TxType.entries[it]) }
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Số tiền", style = AppType.labelMedium, color = c.textMuted)
                val color = when (t) { TxType.EXPENSE -> c.expense; TxType.INCOME -> c.primary; TxType.TRANSFER -> c.text }
                Text(if (vm.amount.isEmpty()) "0 đ" else grouped(vm.amount) + " đ", style = AppType.amountXL, color = color, textAlign = TextAlign.Center)
            }
            AppField("Nhập số tiền", vm.amount, vm::onAmount, placeholder = "0", keyboardType = KeyboardType.Number, error = vm.amountError, leading = Icons.Rounded.Payments)
            if (t != TxType.TRANSFER) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Danh mục", style = AppType.bodyBold, color = c.textMuted)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        vm.categories.forEach { AppChip(it.name, vm.categoryId == it.id, it.icon) { vm.categoryId = it.id } }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(if (t == TxType.TRANSFER) "Từ ví" else "Ví", style = AppType.bodyBold, color = c.textMuted)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.wallets.forEach { AppChip(it.name, vm.walletId == it.id) { vm.walletId = it.id } }
                }
            }
            if (t == TxType.TRANSFER) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Đến ví", style = AppType.bodyBold, color = c.textMuted)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        data.wallets.forEach { AppChip(it.name, vm.toWalletId == it.id) { vm.toWalletId = it.id } }
                    }
                    vm.walletError?.let { Text(it, style = AppType.label, color = c.expense) }
                }
            }
            AppField("Ghi chú", vm.note, { vm.note = it }, placeholder = "Không bắt buộc", leading = Icons.Rounded.EditNote)
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { vm.recurring = !vm.recurring }.padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Repeat, null, tint = c.textMuted)
                Column(Modifier.weight(1f)) {
                    Text("Lặp lại hằng tháng", style = AppType.bodyStrong, color = c.text)
                    Text("Tự tạo vào ngày 07 mỗi tháng", style = AppType.body, color = c.textMuted)
                }
                Switch(
                    checked = vm.recurring, onCheckedChange = { vm.recurring = it },
                )
            }
            Spacer(Modifier.height(4.dp))
        }
        Column(Modifier.padding(16.dp)) {
            AppButton("Lưu giao dịch", { if (vm.save()) nav.pop() })
        }
    }
}

// ---------------- S10 Quét hóa đơn ----------------
@Composable
fun ScanScreen() {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val dark = Color(0xFF0F1F1A)
    Column(Modifier.fillMaxSize().background(dark).padding(horizontal = 20.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White).clickable { nav.pop() }, contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, "Đóng", tint = dark)
            }
            Text("Quét hóa đơn", style = AppType.titleCard, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.FlashOn, "Đèn flash", tint = dark)
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth().height(440.dp).clip(RoundedCornerShape(26.dp)).drawBehind {
                drawRoundRect(
                    c.primary, cornerRadius = androidx.compose.ui.geometry.CornerRadius(26.dp.toPx()),
                    style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 14f))),
                )
            },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier.width(210.dp).rotate(-3f).background(Color.White).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("HIGHLANDS COFFEE", style = AppType.bodyBold, color = dark)
                Text("25 Tràng Tiền, Hà Nội", style = AppType.caption, color = Color(0xFF5B6B64))
                Divider()
                for ((a, b) in listOf("Phin sữa đá (M)" to "39.000", "Bánh mì que" to "20.000")) {
                    Row(Modifier.fillMaxWidth()) { Text(a, style = AppType.caption, color = dark, modifier = Modifier.weight(1f)); Text(b, style = AppType.caption, color = dark) }
                }
                Divider()
                Row(Modifier.fillMaxWidth()) { Text("TỔNG", style = AppType.label, color = dark, modifier = Modifier.weight(1f)); Text("59.000", style = AppType.bodyBold, color = dark) }
                Text("07/12/2026 08:42", style = AppType.caption, color = Color(0xFF5B6B64))
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.clip(CircleShape).background(Color(0xFF0B3B2E)).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Info, null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text("Đặt hóa đơn trong khung, giữ máy thẳng", style = AppType.label, color = Color.White)
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).clickable { nav.push(Route.ConfirmOcr) }, contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Image, "Chọn từ thư viện", tint = dark)
            }
            Box(
                Modifier.size(76.dp).clip(CircleShape).border(4.dp, Color.White, CircleShape).padding(6.dp).clip(CircleShape).background(Color.White)
                    .clickable { nav.push(Route.ConfirmOcr) },
            )
            Spacer(Modifier.size(48.dp))
        }
    }
}

// ---------------- S11 Xác nhận kết quả OCR ----------------
@Composable
fun ConfirmOcrScreen() {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val vm = appViewModel { ConfirmOcrViewModel(finance) }
    val data by vm.data.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(c.surface)) {
        TopBar("Kiểm tra thông tin", onBack = { nav.pop() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(c.primaryTint), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Receipt, null, tint = c.onTint, modifier = Modifier.size(26.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Đã đọc được 4 trường", style = AppType.bodyStrong, color = c.text)
                        Text("Highlands Coffee · 07/12/2026", style = AppType.label, color = c.textMuted)
                    }
                }
            }
            AppCard(fill = c.warningBg) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Warning, null, tint = c.warningText, modifier = Modifier.size(20.dp))
                    Text("Kiểm tra lại trước khi lưu. Trường có dấu ⚠ được đọc với độ tin cậy thấp.", style = AppType.body, color = c.warningText)
                }
            }
            AppField("Cửa hàng", vm.store, { vm.store = it }, error = vm.storeError)
            AppField("Số tiền (đ)", vm.amount, vm::onAmount, keyboardType = KeyboardType.Number,
                helper = "Tổng trên hóa đơn: 59.000 đ", error = vm.amountError)
            AppField("Ngày ⚠", "07/12/2026", {}, helper = "Độ tin cậy thấp, hãy kiểm tra lại")
            Text("Danh mục (gợi ý)", style = AppType.bodyBold, color = c.textMuted)
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                vm.expenseCategories.forEach { AppChip(it.name, vm.categoryId == it.id) { vm.categoryId = it.id } }
            }
            Text("Ví", style = AppType.bodyBold, color = c.textMuted)
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                data.wallets.forEach { AppChip(it.name, vm.walletId == it.id) { vm.walletId = it.id } }
            }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton("Lưu giao dịch", { if (vm.save()) nav.finishScan() })
            AppButton("Chụp lại", { nav.pop() }, style = BtnStyle.Secondary)
        }
    }
}
