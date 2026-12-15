package com.example.myapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapp.domain.FinanceDate
import kotlinx.coroutines.delay

@Composable
fun rememberToday(): Int {
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val today by produceState(
        initialValue = FinanceDate.today(),
        key1 = lifecycle
    ) {
        lifecycle.repeatOnLifecycle(
            Lifecycle.State.STARTED
        ) {
            while (true) {
                value = FinanceDate.today()
                delay(60_000L)
            }
        }
    }

    return today
}