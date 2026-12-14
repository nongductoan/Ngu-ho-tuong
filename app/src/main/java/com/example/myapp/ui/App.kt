package com.example.myapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.myapp.data.AppStore
import com.example.myapp.data.Route
import com.example.myapp.ui.screens.AddGroupExpenseScreen
import com.example.myapp.ui.screens.AddGroupScreen
import com.example.myapp.ui.screens.AddTxnScreen
import com.example.myapp.ui.screens.CategoriesScreen
import com.example.myapp.ui.screens.ConfirmOcrScreen
import com.example.myapp.ui.screens.ForgotScreen
import com.example.myapp.ui.screens.GroupDetailScreen
import com.example.myapp.ui.screens.IntroScreen
import com.example.myapp.ui.screens.JoinGroupScreen
import com.example.myapp.ui.screens.LockScreen
import com.example.myapp.ui.screens.LoginScreen
import com.example.myapp.ui.screens.MainScreen
import com.example.myapp.ui.screens.PlanScreen
import com.example.myapp.ui.screens.RegisterScreen
import com.example.myapp.ui.screens.ScanScreen
import com.example.myapp.ui.screens.SecurityScreen
import com.example.myapp.ui.screens.WalletsScreen
import com.example.myapp.ui.theme.AppTheme

@Composable
fun App() {
    val c = AppTheme.colors
    BackHandler(enabled = AppStore.nav.size > 1) { AppStore.pop() }
    val top = AppStore.nav.last()
    Box(Modifier.fillMaxSize().background(c.bg)) {
        // Vùng thanh cử chỉ cùng màu với thanh điều hướng của app (surfaceContainer) ở màn chính.
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars)
                .background(if (top == Route.Main) c.container else c.bg),
        )
    Box(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        when (val r = AppStore.nav.last()) {
            Route.Intro -> IntroScreen()
            Route.Login -> LoginScreen()
            Route.Register -> RegisterScreen()
            Route.Forgot -> ForgotScreen()
            Route.Main -> MainScreen()
            is Route.AddTxn -> AddTxnScreen(r.type)
            Route.Scan -> ScanScreen()
            Route.ConfirmOcr -> ConfirmOcrScreen()
            Route.Plan -> PlanScreen()
            Route.Wallets -> WalletsScreen()
            Route.Categories -> CategoriesScreen()
            Route.Security -> SecurityScreen()
            Route.Lock -> LockScreen()
            Route.JoinGroup -> JoinGroupScreen()
            Route.AddGroup -> AddGroupScreen()
            is Route.GroupDetail -> GroupDetailScreen(r.id)
            is Route.AddGroupExpense -> AddGroupExpenseScreen(r.id)
        }
    }
    }
}
