package com.example.myapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myapp.data.Category
import com.example.myapp.data.Wallet

/** Biểu tượng thuộc tầng giao diện, model chỉ giữ mã. */
val Category.icon: ImageVector
    get() = when (id) {
        "transport" -> Icons.Rounded.DirectionsCar
        "shopping" -> Icons.Rounded.ShoppingBag
        "bills" -> Icons.Rounded.Bolt
        "health" -> Icons.Rounded.LocalHospital
        "edu" -> Icons.Rounded.MenuBook
        "salary" -> Icons.Rounded.Payments
        "gift" -> Icons.Rounded.CardGiftcard
        "transfer" -> Icons.Rounded.SwapHoriz
        else -> Icons.Rounded.Restaurant
    }

val Wallet.icon: ImageVector
    get() = when (iconKey) {
        "cash" -> Icons.Rounded.Payments
        "bank" -> Icons.Rounded.AccountBalance
        else -> Icons.Rounded.AccountBalanceWallet
    }
