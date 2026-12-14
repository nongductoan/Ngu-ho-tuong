package com.example.myapp

import android.app.Application
import com.example.myapp.di.AppContainer

class MyApp : Application() {
    val container by lazy { AppContainer(this) }
}
