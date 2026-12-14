package com.example.myapp

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapp.ui.App
import com.example.myapp.ui.navigation.NavViewModel
import com.example.myapp.ui.navigation.Route
import com.example.myapp.ui.viewmodel.AppViewModel
import com.example.myapp.ui.theme.MyAppTheme

class MainActivity : ComponentActivity() {
    private val appViewModel: AppViewModel by viewModels {
        val c = (application as MyApp).container
        viewModelFactory { initializer { AppViewModel(c.auth, c.finance, c.settings) } }
    }
    private val nav: NavViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        nav.start(if (appViewModel.signedIn) Route.Main else Route.Intro)
        setContent {
            val darkMode by appViewModel.darkMode.collectAsStateWithLifecycle()
            val dark = darkMode ?: isSystemInDarkTheme()
            // Icon thanh trạng thái/điều hướng theo giao diện của app, không theo hệ thống.
            LaunchedEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            MyAppTheme(darkTheme = dark) {
                if (appViewModel.ready) App(nav)
            }
        }
    }
}
