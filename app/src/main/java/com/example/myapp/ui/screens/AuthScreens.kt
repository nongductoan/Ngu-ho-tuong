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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapp.data.AppStore
import com.example.myapp.data.Route
import com.example.myapp.ui.AppButton
import com.example.myapp.ui.AppCard
import com.example.myapp.ui.AppField
import com.example.myapp.ui.BtnStyle
import com.example.myapp.ui.TopBar
import com.example.myapp.ui.theme.AppTheme
import com.example.myapp.ui.theme.AppType

private fun validEmail(s: String) = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(s.trim())
private fun validPassword(s: String) = s.length >= 8 && s.any { it.isLetter() } && s.any { it.isDigit() }

@Composable
fun IntroScreen() {
    val c = AppTheme.colors
    Column(Modifier.fillMaxSize().background(c.surface)) {
        Box(
            Modifier.padding(16.dp).fillMaxWidth().weight(1f).clip(RoundedCornerShape(28.dp)).background(c.primaryDeep),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.align(Alignment.TopStart).offset((-60).dp, (-70).dp).size(260.dp).clip(CircleShape).background(c.containerLowest.copy(alpha = 0.55f)))
            Box(Modifier.align(Alignment.BottomEnd).offset(40.dp, 30.dp).size(180.dp).rotate(18f).clip(RoundedCornerShape(48.dp)).background(c.tertiaryContainer))
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Box(Modifier.size(112.dp).clip(RoundedCornerShape(36.dp)).background(c.primary), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.AccountBalanceWallet, null, tint = c.onPrimary, modifier = Modifier.size(56.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((ic, s) in listOf(Icons.Rounded.Savings to "Ngân sách", Icons.Rounded.Groups to "Chia tiền nhóm", Icons.Rounded.CloudDone to "Offline")) {
                        Row(
                            Modifier.height(28.dp).clip(RoundedCornerShape(8.dp)).background(c.containerLowest).padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(ic, null, tint = c.text, modifier = Modifier.size(16.dp))
                            Text(s, style = AppType.labelMedium, color = c.text)
                        }
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Quản lý chi tiêu cá nhân và chi tiêu nhóm", style = AppType.headline, color = c.text)
            Text("Ghi chép nhanh, đặt ngân sách, chia tiền với bạn bè. Vẫn dùng được khi mất mạng.", style = AppType.bodyStrong, color = c.textMuted)
        }
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton("Tạo tài khoản", { AppStore.push(Route.Register) })
            AppButton("Tôi đã có tài khoản", { AppStore.push(Route.Login) }, style = BtnStyle.Secondary)
        }
    }
}

@Composable
fun LoginScreen() {
    val c = AppTheme.colors
    var email by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var tried by rememberSaveable { mutableStateOf(false) }
    val emailErr = if (tried && !validEmail(email)) "Email không đúng định dạng" else null
    var authErr by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val passErr = if (tried && pass.isEmpty()) "Vui lòng nhập mật khẩu" else authErr
    Column(
        Modifier.fillMaxSize().background(c.surface).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(top = 40.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(c.primaryDeep), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AccountBalanceWallet, null, tint = c.onDeep, modifier = Modifier.size(28.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Đăng nhập", style = AppType.headline, color = c.text)
            Text("Đăng nhập để đồng bộ dữ liệu giữa các thiết bị.", style = AppType.body, color = c.textMuted)
        }
        Spacer(Modifier.height(8.dp))
        AppField("Email", email, { email = it }, placeholder = "ten@email.com", error = emailErr, keyboardType = KeyboardType.Email, leading = Icons.Rounded.Mail)
        AppField("Mật khẩu", pass, { pass = it; authErr = null }, placeholder = "Nhập mật khẩu", error = passErr, password = true, leading = Icons.Rounded.Lock)
        Text(
            "Quên mật khẩu?", style = AppType.labelLarge, color = c.primary,
            modifier = Modifier.align(Alignment.End).clip(CircleShape).clickable { AppStore.push(Route.Forgot) }.padding(horizontal = 12.dp, vertical = 12.dp),
        )
        AppButton("Đăng nhập", {
            tried = true
            if (validEmail(email) && pass.isNotEmpty()) scope.launch {
                authErr = com.example.myapp.data.Auth.login(email, pass)
                if (authErr == null) AppStore.reset(Route.Main)
            }
        })
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.weight(1f).height(1.dp).background(c.outline))
            Text("hoặc", style = AppType.body, color = c.textMuted)
            Box(Modifier.weight(1f).height(1.dp).background(c.outline))
        }
        AppButton("Tiếp tục với Google (demo)", { scope.launch { com.example.myapp.data.Auth.demoGoogle(); AppStore.reset(Route.Main) } }, style = BtnStyle.Secondary, icon = Icons.Rounded.AccountCircle)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center) {
            Text("Chưa có tài khoản? ", style = AppType.body, color = c.textMuted)
            Text("Đăng ký", style = AppType.labelLarge, color = c.primary, modifier = Modifier.clickable { AppStore.push(Route.Register) })
        }
    }
}

@Composable
fun RegisterScreen() {
    var regErr by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val c = AppTheme.colors
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var pass2 by rememberSaveable { mutableStateOf("") }
    var agree by rememberSaveable { mutableStateOf(false) }
    var tried by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(c.surface)) {
        TopBar("Tạo tài khoản", onBack = { AppStore.pop() })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Chỉ mất một phút. Bạn có thể dùng ngay cả khi chưa xác minh email.", style = AppType.body, color = c.textMuted)
            AppField("Họ và tên", name, { name = it }, placeholder = "Nguyễn Văn An", error = if (tried && name.isBlank()) "Vui lòng nhập họ tên" else null)
            AppField("Email", email, { email = it; regErr = null }, placeholder = "ten@email.com", keyboardType = KeyboardType.Email,
                error = if (tried && !validEmail(email)) "Email không đúng định dạng" else regErr)
            AppField("Mật khẩu", pass, { pass = it }, password = true, placeholder = "Tối thiểu 8 ký tự",
                error = if (tried && !validPassword(pass)) "Tối thiểu 8 ký tự, gồm chữ và số" else null)
            AppField("Nhập lại mật khẩu", pass2, { pass2 = it }, password = true, placeholder = "Nhập lại mật khẩu",
                error = if (tried && pass2 != pass) "Mật khẩu nhập lại không khớp" else null)
            Row(Modifier.clickable { agree = !agree }, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Box(
                    Modifier.size(24.dp).padding(3.dp).clip(RoundedCornerShape(2.dp)).background(if (agree) c.primary else Color.Transparent).then(if (agree) Modifier else Modifier.border(2.dp, c.textMuted, RoundedCornerShape(2.dp))),
                    contentAlignment = Alignment.Center,
                ) { if (agree) Icon(Icons.Rounded.Check, "Đã đồng ý", tint = c.onPrimary, modifier = Modifier.size(16.dp)) }
                Text("Tôi đồng ý với Điều khoản sử dụng và Chính sách quyền riêng tư", style = AppType.body, color = c.text)
            }
            if (tried && !agree) Text("Bạn cần đồng ý điều khoản để tiếp tục", style = AppType.caption, color = c.expense)
        }
        Column(Modifier.padding(20.dp)) {
            AppButton("Tạo tài khoản", {
                tried = true
                if (name.isNotBlank() && validEmail(email) && validPassword(pass) && pass == pass2 && agree) scope.launch {
                    regErr = com.example.myapp.data.Auth.register(name, email, pass)
                    if (regErr == null) AppStore.reset(Route.Main)
                }
            })
        }
    }
}

@Composable
fun ForgotScreen() {
    val c = AppTheme.colors
    var email by rememberSaveable { mutableStateOf("") }
    var sent by rememberSaveable { mutableStateOf(false) }
    var tried by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(c.surface)) {
        TopBar("Quên mật khẩu", onBack = { AppStore.pop() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.size(80.dp).clip(RoundedCornerShape(28.dp)).background(c.primaryDeep), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Mail, null, tint = c.onDeep, modifier = Modifier.size(36.dp))
            }
            Text("Đặt lại mật khẩu", style = AppType.headline, color = c.text)
            Text("Nhập email đã đăng ký. Chúng tôi sẽ gửi liên kết đặt lại mật khẩu vào hộp thư của bạn.", style = AppType.body, color = c.textMuted)
            AppField("Email", email, { email = it; sent = false }, placeholder = "ten@email.com", keyboardType = KeyboardType.Email,
                error = if (tried && !validEmail(email)) "Email không đúng định dạng" else null)
            AppCard(fill = c.warningBg) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Info, null, tint = c.warningText, modifier = Modifier.size(20.dp))
                    Text(
                        if (sent) "Đã gửi liên kết tới $email. Kiểm tra cả thư mục Spam."
                        else "Liên kết có hiệu lực trong 60 phút. Kiểm tra cả thư mục Spam nếu không thấy email.",
                        style = AppType.body, color = c.warningText,
                    )
                }
            }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton("Gửi liên kết", { tried = true; if (validEmail(email)) sent = true })
            AppButton("Quay lại đăng nhập", { AppStore.pop() }, style = BtnStyle.Text)
        }
    }
}

/** S05: màn hình nhập PIN (demo: mã đúng là 1234). */
@Composable
fun LockScreen() {
    val c = AppTheme.colors
    var pin by rememberSaveable { mutableStateOf("") }
    var wrong by rememberSaveable { mutableStateOf(false) }
    fun press(k: String) {
        if (pin.length >= 4) return
        pin += k
        wrong = false
        if (pin.length == 4) {
            if (pin == "1234") AppStore.pop() else { wrong = true; pin = "" }
        }
    }
    Column(
        Modifier.fillMaxSize().background(c.surface).padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))
        Box(Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(c.primaryDeep), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Lock, null, tint = c.onDeep, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("Nhập mã PIN", style = AppType.titleScreen.copy(fontSize = 24.sp, lineHeight = 32.sp), color = c.text)
        Spacer(Modifier.height(8.dp))
        Text(
            if (wrong) "Sai mã PIN, thử lại (demo: 1234)" else "Xin chào ${com.example.myapp.data.Auth.firstName}, nhập PIN để mở ứng dụng",
            style = AppType.body, color = if (wrong) c.expense else c.textMuted, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            for (i in 0 until 4) {
                Box(
                    Modifier.size(16.dp).clip(CircleShape)
                        .background(if (i < pin.length) c.primary else Color.Transparent)
                        .then(if (i < pin.length) Modifier else Modifier.border(2.dp, c.outlineStrong, CircleShape)),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (r in listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("fp", "0", "del"))) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (k in r) {
                        Box(
                            Modifier.size(76.dp).clip(CircleShape)
                                .background(if (k == "fp" || k == "del") Color.Transparent else c.containerHigh)
                                .clickable {
                                    when (k) {
                                        "del" -> pin = pin.dropLast(1)
                                        "fp" -> AppStore.pop()
                                        else -> press(k)
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            when (k) {
                                "fp" -> Icon(Icons.Rounded.Fingerprint, "Dùng vân tay", tint = c.primary, modifier = Modifier.size(32.dp))
                                "del" -> Icon(Icons.AutoMirrored.Rounded.Backspace, "Xóa", tint = c.textMuted)
                                else -> Text(k, style = AppType.headline, color = c.text, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Quên mã PIN? Đăng nhập lại", style = AppType.labelLarge, color = c.primary, modifier = Modifier.clip(CircleShape).clickable { AppStore.reset(Route.Login) }.padding(horizontal = 12.dp, vertical = 12.dp))
    }
}
