package com.example.myapp.ui.screens

import com.example.myapp.ui.GradientMark
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import com.example.myapp.ui.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.example.myapp.R
import com.example.myapp.ui.navigation.LocalNav
import com.example.myapp.ui.navigation.Route
import com.example.myapp.ui.viewmodel.appViewModel
import com.example.myapp.ui.viewmodel.LoginViewModel
import com.example.myapp.ui.viewmodel.RegisterViewModel
import com.example.myapp.ui.viewmodel.ForgotViewModel
import com.example.myapp.ui.viewmodel.LockViewModel
import com.example.myapp.ui.AppButton
import com.example.myapp.ui.AppCard
import com.example.myapp.ui.AppField
import com.example.myapp.ui.BtnStyle
import com.example.myapp.ui.TopBar
import com.example.myapp.ui.theme.AppTheme
import com.example.myapp.ui.theme.AppType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IntroScreen() {
    val c = AppTheme.colors
    val nav = LocalNav.current
    // Cuộn được để chữ to hoặc xoay ngang không ép hero; hero cao theo tỉ lệ màn hình, tối thiểu 220dp.
    BoxWithConstraints(Modifier.fillMaxSize().background(c.bg)) {
    val heroHeight = (maxHeight * 0.55f).coerceAtLeast(220.dp)
    Column(Modifier.align(Alignment.TopCenter).widthIn(max = 480.dp).fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)) {
        Box(
            Modifier.padding(16.dp).fillMaxWidth().heightIn(min = heroHeight).clip(RoundedCornerShape(32.dp))
                .background(Brush.linearGradient(listOf(c.hero, c.heroEnd))),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.align(Alignment.TopEnd).offset(80.dp, (-80).dp).size(300.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.07f)))
            Box(Modifier.align(Alignment.BottomStart).offset((-70).dp, 60.dp).size(220.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.07f)))
            Column(Modifier.padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Box(Modifier.size(112.dp).clip(RoundedCornerShape(36.dp)).background(c.card), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.AccountBalanceWallet, null, tint = c.primary, modifier = Modifier.size(56.dp))
                }
                FlowRow(
                    Modifier.padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for ((ic, s) in listOf(Icons.Rounded.Savings to "Ngân sách", Icons.Rounded.Groups to "Chia tiền nhóm", Icons.Rounded.CloudDone to "Offline")) {
                        Row(
                            Modifier.heightIn(min = 32.dp).clip(CircleShape).background(c.card).padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(ic, null, tint = c.primary, modifier = Modifier.size(16.dp))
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
            AppButton("Tạo tài khoản", { nav.push(Route.Register) })
            AppButton("Tôi đã có tài khoản", { nav.push(Route.Login) }, style = BtnStyle.Secondary)
        }
    }
    }
}

@Composable
fun LoginScreen() {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val vm = appViewModel { LoginViewModel(auth) }
    BoxWithConstraints(Modifier.fillMaxSize().background(c.bg).imePadding()) {
        // Rộng tối đa 420dp (340dp khi xoay ngang) để hero không giãn không kéo giãn hero; cuộn được khi bàn phím mở; chân trang bám đáy khi nội dung ngắn hơn màn hình.
        Column(Modifier.align(Alignment.TopCenter).widthIn(max = if (maxWidth > maxHeight) 340.dp else 420.dp).fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)) {
            LoginHero(onBack = if (nav.stack.size > 1) ({ nav.pop() }) else null)
            LoginTitle()
            LoginCard(Modifier.padding(horizontal = 16.dp).padding(top = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LoginField("Email", vm.email, { vm.email = it }, "ten@email.com", R.drawable.login_ic_mail, error = vm.emailError, keyboardType = KeyboardType.Email)
                    LoginField("Mật khẩu", vm.password, vm::onPassword, "Nhập mật khẩu", R.drawable.login_ic_lock, error = vm.passwordError, password = true)
                    Text(
                        "Quên mật khẩu?", style = AppType.labelLarge.copy(fontSize = 13.sp), color = c.primary,
                        modifier = Modifier.align(Alignment.End).clip(CircleShape).clickable(role = Role.Button) { nav.push(Route.Forgot) }.padding(horizontal = 6.dp, vertical = 8.dp),
                    )
                    LoginButton(if (vm.busy) "Đang đăng nhập…" else "Đăng nhập", { vm.login { nav.reset(Route.Main) } }, enabled = !vm.busy)
                }
            }
            Spacer(Modifier.weight(1f))
            LoginFooter(onRegister = { nav.push(Route.Register) })
        }
    }
}

@Composable
fun RegisterScreen() {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val vm = appViewModel { RegisterViewModel(auth) }
    Column(Modifier.fillMaxSize().background(c.bg)) {
        TopBar("Tạo tài khoản", onBack = { nav.pop() })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Chỉ mất một phút. Bạn có thể dùng ngay cả khi chưa xác minh email.", style = AppType.body, color = c.textMuted)
            AppField("Họ và tên", vm.name, { vm.name = it }, placeholder = "Nguyễn Văn An", error = vm.nameError)
            AppField("Email", vm.email, vm::onEmail, placeholder = "ten@email.com", keyboardType = KeyboardType.Email,
                error = vm.emailError)
            AppField("Mật khẩu", vm.password, { vm.password = it }, password = true, placeholder = "Tối thiểu 8 ký tự",
                error = vm.passwordError)
            AppField("Nhập lại mật khẩu", vm.confirm, { vm.confirm = it }, password = true, placeholder = "Nhập lại mật khẩu",
                error = vm.confirmError)
            Row(Modifier.clickable { vm.agree = !vm.agree }, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Box(
                    Modifier.size(24.dp).padding(3.dp).clip(RoundedCornerShape(2.dp)).background(if (vm.agree) c.primary else Color.Transparent).then(if (vm.agree) Modifier else Modifier.border(2.dp, c.textMuted, RoundedCornerShape(2.dp))),
                    contentAlignment = Alignment.Center,
                ) { if (vm.agree) Icon(Icons.Rounded.Check, "Đã đồng ý", tint = c.onPrimary, modifier = Modifier.size(16.dp)) }
                Text("Tôi đồng ý với Điều khoản sử dụng và Chính sách quyền riêng tư", style = AppType.body, color = c.text)
            }
            if (vm.agreeError) Text("Bạn cần đồng ý điều khoản để tiếp tục", style = AppType.caption, color = c.expense)
        }
        Column(Modifier.padding(20.dp)) {
            AppButton(if (vm.busy) "Đang tạo…" else "Tạo tài khoản", { vm.register { nav.reset(Route.Main) } }, enabled = !vm.busy)
        }
    }
}

@Composable
fun ForgotScreen() {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val vm = appViewModel { ForgotViewModel(auth) }
    Column(Modifier.fillMaxSize().background(c.bg)) {
        TopBar("Quên mật khẩu", onBack = { nav.pop() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            GradientMark(Icons.Rounded.Mail, 80.dp)
            Text("Đặt lại mật khẩu", style = AppType.headline, color = c.text)
            Text("Nhập email đã đăng ký. Chúng tôi sẽ gửi liên kết đặt lại mật khẩu vào hộp thư của bạn.", style = AppType.body, color = c.textMuted)
            AppField("Email", vm.email, vm::onEmail, placeholder = "ten@email.com", keyboardType = KeyboardType.Email,
                error = vm.emailError)
            AppCard(fill = c.warningBg) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Info, null, tint = c.warningText, modifier = Modifier.size(20.dp))
                    Text(
                        if (vm.sent) "Nếu ${vm.email} đã đăng ký, liên kết đã được gửi tới đó. Kiểm tra cả thư mục Spam."
                        else "Liên kết có hiệu lực trong 60 phút. Kiểm tra cả thư mục Spam nếu không thấy email.",
                        style = AppType.body, color = c.warningText,
                    )
                }
            }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(if (vm.busy) "Đang gửi…" else "Gửi liên kết", vm::send, enabled = !vm.busy)
            AppButton("Quay lại đăng nhập", { nav.pop() }, style = BtnStyle.Text)
        }
    }
}

/** S05: màn hình nhập PIN (demo: mã đúng là 1234). */
@Composable
fun LockScreen() {
    val c = AppTheme.colors
    val nav = LocalNav.current
    val vm = appViewModel { LockViewModel(auth) }
    Column(
        Modifier.fillMaxSize().background(c.bg).padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))
        GradientMark(Icons.Rounded.Lock, 72.dp)
        Spacer(Modifier.height(16.dp))
        Text("Nhập mã PIN", style = AppType.titleScreen.copy(fontSize = 24.sp, lineHeight = 32.sp), color = c.text)
        Spacer(Modifier.height(8.dp))
        Text(
            if (vm.wrong) "Sai mã PIN, thử lại (demo: 1234)" else "Xin chào ${vm.firstName}, nhập PIN để mở ứng dụng",
            style = AppType.body, color = if (vm.wrong) c.expense else c.textMuted, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            for (i in 0 until 4) {
                Box(
                    Modifier.size(16.dp).clip(CircleShape)
                        .background(if (i < vm.pin.length) c.primary else Color.Transparent)
                        .then(if (i < vm.pin.length) Modifier else Modifier.border(2.dp, c.outlineStrong, CircleShape)),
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
                                .background(if (k == "fp" || k == "del") Color.Transparent else c.card)
                                .clickable {
                                    when (k) {
                                        "del" -> vm.delete()
                                        "fp" -> nav.pop()
                                        else -> vm.press(k) { nav.pop() }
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
        Text("Quên mã PIN? Đăng nhập lại", style = AppType.labelLarge, color = c.primary, modifier = Modifier.clip(CircleShape).clickable { nav.reset(Route.Login) }.padding(horizontal = 12.dp, vertical = 12.dp))
    }
}
