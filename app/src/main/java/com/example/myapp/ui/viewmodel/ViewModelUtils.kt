package com.example.myapp.ui.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.MyApp
import com.example.myapp.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Tạo (hoặc lấy lại) ViewModel của màn hiện tại, tiêm repository từ [AppContainer]. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(crossinline create: AppContainer.() -> VM): VM {
    val container = (LocalContext.current.applicationContext as MyApp).container
    return viewModel { container.create() }
}

/** Biến đổi một StateFlow thành trạng thái giao diện. */
fun <T, R> ViewModel.mapState(source: StateFlow<T>, transform: (T) -> R): StateFlow<R> =
    source.map(transform).stateIn(viewModelScope, SharingStarted.Eagerly, transform(source.value))

internal fun digits(s: String) = s.filter { it.isDigit() }.take(12)
