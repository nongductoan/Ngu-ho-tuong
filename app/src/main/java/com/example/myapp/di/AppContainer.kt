package com.example.myapp.di

import android.content.Context
import com.example.myapp.data.AuthRepository
import com.example.myapp.data.FinanceRepository
import com.example.myapp.data.FirebaseAuthRepository
import com.example.myapp.data.RoomFinanceRepository
import com.example.myapp.data.SettingsRepository
import com.google.firebase.firestore.FirebaseFirestore

/** Nơi tạo các repository (tiêm phụ thuộc thủ công). */
class AppContainer(context: Context) {
    val finance: FinanceRepository = RoomFinanceRepository(context.applicationContext)

    val auth: AuthRepository = FirebaseAuthRepository(finance)
    val settings = SettingsRepository()

    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }
}
