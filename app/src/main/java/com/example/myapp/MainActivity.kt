package com.example.myapp

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import com.example.myapp.data.AppStore
import com.example.myapp.data.Auth
import com.example.myapp.data.Route
import com.example.myapp.data.Persistence
import com.example.myapp.ui.App
import com.example.myapp.ui.theme.MyAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Auth.restore(applicationContext)
        if (Auth.signedIn && AppStore.nav.size == 1 && AppStore.nav[0] == Route.Intro) AppStore.reset(Route.Main)
        Persistence.start(applicationContext)
        setContent {
            val dark = AppStore.darkMode ?: isSystemInDarkTheme()
            // Icon thanh trạng thái/điều hướng theo giao diện của app, không theo hệ thống.
            LaunchedEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            MyAppTheme(darkTheme = dark) {
                if (Persistence.ready) App()
            }
        }
    }
}
