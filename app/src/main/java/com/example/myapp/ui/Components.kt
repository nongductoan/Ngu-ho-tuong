package com.example.myapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapp.data.Wallet
import com.example.myapp.domain.Catalog
import com.example.myapp.data.TxType
import com.example.myapp.data.Txn
import com.example.myapp.data.vnd
import com.example.myapp.data.vndSigned
import com.example.myapp.ui.theme.AppTheme
import com.example.myapp.ui.theme.AppType

enum class BtnStyle { Primary, Secondary, Tonal, Danger, Text }

/** Màu vùng chứa icon (M3 container roles). */
enum class Tone { Primary, Expense, Warning, Info, Accent, Plain }

/** Nút M3 dạng viên thuốc, cao 56dp (nút hành động chính của màn). */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: BtnStyle = BtnStyle.Primary,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val c = AppTheme.colors
    val spec: Triple<Color, Color, Color?> = when (style) {
        BtnStyle.Primary -> Triple(c.primary, c.onPrimary, null)
        BtnStyle.Secondary -> Triple(Color.Transparent, c.primary, c.outlineStrong)
        BtnStyle.Tonal -> Triple(c.primaryTint, c.onTint, null)
        BtnStyle.Danger -> Triple(Color.Transparent, c.expense, c.outlineStrong)
        BtnStyle.Text -> Triple(Color.Transparent, c.primary, null)
    }
    Row(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .clip(CircleShape)
            .background(spec.first)
            .then(if (spec.third != null) Modifier.border(1.dp, spec.third!!, CircleShape) else Modifier)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = spec.second, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = AppType.button, color = spec.second)
    }
}

/** Nút nhỏ 40dp (tonal hoặc viền), dùng trong thẻ. */
@Composable
fun SmallButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    outlined: Boolean = false,
    fill: Boolean = false,
) {
    val c = AppTheme.colors
    val fg = if (outlined) c.textMuted else c.onTint
    Box(modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .then(if (fill) Modifier.fillMaxWidth() else Modifier)
                .height(40.dp)
                .clip(CircleShape)
                .background(if (outlined) Color.Transparent else c.primaryTint)
                .then(if (outlined) Modifier.border(1.dp, c.outline, CircleShape) else Modifier)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
            Text(text, style = AppType.labelLarge, color = fg)
        }
    }
}

/** Ô nhập M3 dạng viền, nhãn nổi bên trong viền. */
@Composable
fun AppField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    helper: String? = null,
    password: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailing: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    leading: ImageVector? = null,
) {
    val c = AppTheme.colors
    var show by remember { mutableStateOf(false) }
    val trailingContent: (@Composable () -> Unit)? = if (password) {
        {
            IconButton(onClick = { show = !show }) {
                Icon(
                    if (show) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (show) "Ẩn mật khẩu" else "Hiện mật khẩu",
                    tint = c.textMuted,
                )
            }
        }
    } else trailing
    val msg = error ?: helper
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder) }) else null,
        leadingIcon = leading?.let { { Icon(it, null) } },
        trailingIcon = trailingContent,
        supportingText = msg?.let { { Text(it) } },
        isError = error != null,
        singleLine = singleLine,
        textStyle = AppType.bodyStrong.copy(color = c.text),
        visualTransformation = if (password && !show) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    )
}

/** Thẻ M3 dạng tonal (surfaceContainerLow), bo góc 16, không viền. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    fill: Color? = null,
    border: Boolean = false,
    radius: Dp = 16.dp,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = AppTheme.colors
    val shape = RoundedCornerShape(radius)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill ?: c.card)
            .then(if (border) Modifier.border(1.dp, c.outline, shape) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun AppIconButton(icon: ImageVector, desc: String, onClick: () -> Unit, tint: Color? = null) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Icon(icon, contentDescription = desc, tint = tint ?: AppTheme.colors.textMuted)
    }
}

/** Top app bar M3 (small): cao 64dp, tiêu đề Title Large. */
@Composable
fun TopBar(title: String, onBack: (() -> Unit)? = null, navIcon: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack, actions: @Composable RowScope.() -> Unit = {}) {
    val c = AppTheme.colors
    Row(
        Modifier.fillMaxWidth().height(64.dp).padding(start = if (onBack != null) 4.dp else 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            AppIconButton(navIcon, if (navIcon == Icons.AutoMirrored.Rounded.ArrowBack) "Quay lại" else "Đóng", onBack, tint = c.text)
            Spacer(Modifier.width(4.dp))
        }
        Text(title, style = AppType.titleScreen, color = c.text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        actions()
    }
}

/** Filter chip M3: cao 32dp, bo 8dp, chọn thì nền secondaryContainer kèm dấu tích. */
@Composable
fun AppChip(text: String, selected: Boolean, icon: ImageVector? = null, onClick: () -> Unit) {
    val c = AppTheme.colors
    val shape = RoundedCornerShape(8.dp)
    val lead = if (selected) Icons.Rounded.Check else icon
    Box(Modifier.heightIn(min = 48.dp).clickable(role = Role.Checkbox, onClick = onClick), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .height(32.dp)
                .clip(shape)
                .background(if (selected) c.primaryTint else Color.Transparent)
                .then(if (!selected) Modifier.border(1.dp, c.outline, shape) else Modifier)
                .padding(start = if (lead != null) 8.dp else 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (lead != null) Icon(lead, null, tint = if (selected) c.onTint else c.primary, modifier = Modifier.size(18.dp))
            Text(text, style = AppType.labelLarge, color = if (selected) c.onTint else c.textMuted)
        }
    }
}

/** Segmented button M3 (dạng viền, đoạn chọn có dấu tích). */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = AppTheme.colors
    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        Row(Modifier.fillMaxWidth().height(40.dp).clip(CircleShape).border(1.dp, c.outlineStrong, CircleShape)) {
            options.forEachIndexed { i, o ->
                if (i > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(c.outlineStrong))
                val on = i == selected
                Row(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (on) c.primaryTint else Color.Transparent)
                        .clickable(role = Role.Tab) { onSelect(i) },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (on) Icon(Icons.Rounded.Check, null, tint = c.onTint, modifier = Modifier.size(18.dp))
                    Text(o, style = AppType.labelLarge, color = if (on) c.onTint else c.text, maxLines = 1)
                }
            }
        }
    }
}

/** Màu nền và màu icon cho từng tông. */
@Composable
fun toneColors(tone: Tone): Pair<Color, Color> {
    val c = AppTheme.colors
    return when (tone) {
        Tone.Primary -> c.primaryDeep to c.onDeep
        Tone.Expense -> c.errorContainer to c.onErrorContainer
        Tone.Warning -> c.warningBg to c.warningText
        Tone.Info -> c.primaryTint to c.onTint
        Tone.Accent -> c.tertiaryContainer to c.onTertiaryContainer
        Tone.Plain -> Color.Transparent to c.textMuted
    }
}

/** Vùng chứa icon tròn 40dp (leading của list item M3). */
@Composable
fun IconBadge(icon: ImageVector, tone: Tone = Tone.Primary, size: Dp = 40.dp) {
    val (bg, fg) = toneColors(tone)
    Box(Modifier.size(if (tone == Tone.Plain) 24.dp else size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(if (tone == Tone.Plain || size >= 48.dp) 24.dp else 22.dp))
    }
}

/** Linear progress M3: cao 4dp, có khoảng hở và chấm dừng ở cuối track. */
@Composable
fun AppProgress(ratio: Float) {
    val c = AppTheme.colors
    val (bar, track) = when {
        ratio > 1f -> c.expense to c.errorContainer
        ratio >= 0.8f -> c.warningBar to c.warningBg
        else -> c.primary to c.primaryTint
    }
    val r = ratio.coerceIn(0.02f, 1f)
    Row(Modifier.fillMaxWidth().height(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(r).fillMaxHeight().clip(CircleShape).background(bar))
        if (r < 1f) {
            Box(Modifier.weight(1f - r).fillMaxHeight().clip(CircleShape).background(track), contentAlignment = Alignment.CenterEnd) {
                Box(Modifier.size(4.dp).clip(CircleShape).background(bar))
            }
        }
    }
}

/** FAB M3 (primaryContainer, bo 16). Có label thì thành Extended FAB. */
@Composable
fun AppFab(onClick: () -> Unit, modifier: Modifier = Modifier, desc: String = "Thêm", label: String? = null, icon: ImageVector = Icons.Rounded.Add) {
    val c = AppTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .shadow(6.dp, shape)
            .height(56.dp)
            .clip(shape)
            .background(c.primaryDeep)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 16.dp, end = if (label != null) 20.dp else 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, if (label == null) desc else null, tint = c.onDeep)
        if (label != null) Text(label, style = AppType.button, color = c.onDeep)
    }
}

/** Tiêu đề mục: Title Medium + nút chữ. */
@Composable
fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) {
    val c = AppTheme.colors
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = AppType.titleCard, color = c.text, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(
                action, style = AppType.labelLarge, color = c.primary,
                modifier = Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onAction).padding(horizontal = 12.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
fun Divider() = HorizontalDivider(color = AppTheme.colors.outline)

fun toneFor(t: Txn): Tone = when {
    t.type == TxType.INCOME -> Tone.Primary
    t.type == TxType.TRANSFER -> Tone.Info
    t.categoryId == "transport" -> Tone.Info
    t.categoryId == "shopping" -> Tone.Accent
    t.categoryId == "health" -> Tone.Expense
    else -> Tone.Warning
}

/** List item M3 3 phần cho một giao dịch: icon tròn, tiêu đề + dòng phụ, số tiền. */
@Composable
fun TxnRow(t: Txn, wallets: List<Wallet>, onClick: () -> Unit = {}) {
    val c = AppTheme.colors
    val cat = Catalog.category(t.categoryId)
    fun walletName(id: String) = wallets.firstOrNull { it.id == id }?.name ?: "?"
    val meta = if (t.type == TxType.TRANSFER) {
        "${walletName(t.walletId)} → ${t.toWalletId?.let { walletName(it) } ?: "?"}"
    } else "${cat.name} · ${walletName(t.walletId)}"
    val (amountText, amountColor) = when (t.type) {
        TxType.EXPENSE -> t.amount.vndSigned(false) to c.expense
        TxType.INCOME -> t.amount.vndSigned(true) to c.primary
        TxType.TRANSFER -> t.amount.vnd() to c.text
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(onClick = onClick).padding(start = 16.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(cat.icon, toneFor(t))
        Column(Modifier.weight(1f)) {
            Text(t.title, style = AppType.bodyStrong, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(meta, style = AppType.body, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(amountText, style = AppType.bodyBold, color = amountColor)
    }
}

/** List item M3 chung (icon + tiêu đề + dòng phụ + phần bên phải). */
@Composable
fun ListRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tone: Tone = Tone.Primary,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    val c = AppTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = if (subtitle != null) 72.dp else 56.dp)
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, tone)
        Column(Modifier.weight(1f)) {
            Text(title, style = AppType.bodyStrong, color = c.text)
            if (subtitle != null) Text(subtitle, style = AppType.body, color = c.textMuted)
        }
        trailing()
    }
}
