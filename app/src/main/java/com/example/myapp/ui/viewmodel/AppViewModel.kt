package com.example.myapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.AuthRepository
import com.example.myapp.data.FinanceRepository
import com.example.myapp.data.SettingsRepository
import kotlinx.coroutines.launch

/** Khởi động ứng dụng: nạp dữ liệu của phiên đăng nhập đã lưu và cung cấp giao diện sáng/tối. */
class AppViewModel(
    private val auth: AuthRepository,
    private val finance: FinanceRepository,
    settingsRepo: SettingsRepository,
) : ViewModel() {
    var ready by mutableStateOf(false)
        private set
    val signedIn: Boolean get() = auth.session.value != null
    val darkMode = mapState(settingsRepo.settings) { it.darkMode }

    init {
        viewModelScope.launch {
            try {
                auth.session.value?.let { session ->
                    finance.openUser(session)
                }
            } finally {
                ready = true
            }
        }
    }
}
