package com.example.myapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildFriendly
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myapp.data.Category
import com.example.myapp.data.Wallet

val CATEGORY_ICON_OPTIONS: List<Pair<String, ImageVector>> = listOf(
    // 1. Ăn uống
    "food" to Icons.Rounded.Restaurant,
    "fastfood" to Icons.Rounded.Fastfood,
    "cafe" to Icons.Rounded.LocalCafe,
    "bakery" to Icons.Rounded.BakeryDining,
    "bar" to Icons.Rounded.LocalBar,

    // 2. Mua sắm & Làm đẹp
    "shopping" to Icons.Rounded.ShoppingBag,
    "clothes" to Icons.Rounded.Checkroom,
    "beauty" to Icons.Rounded.ContentCut,

    // 3. Nhà cửa & Tiện ích
    "home" to Icons.Rounded.Home,
    "bills" to Icons.Rounded.Bolt,
    "water" to Icons.Rounded.WaterDrop,
    "wifi" to Icons.Rounded.Wifi,
    "repair" to Icons.Rounded.Build,

    // 4. Di chuyển
    "motorbike" to Icons.Rounded.TwoWheeler,
    "transport" to Icons.Rounded.DirectionsCar,
    "gas" to Icons.Rounded.LocalGasStation,
    "bus" to Icons.Rounded.DirectionsBus,
    "bike" to Icons.Rounded.DirectionsBike,
    "travel" to Icons.Rounded.Flight,

    // 5. Thể thao
    "soccer" to Icons.Rounded.SportsSoccer,
    "basketball" to Icons.Rounded.SportsBasketball,
    "tennis" to Icons.Rounded.SportsTennis,
    "gym" to Icons.Rounded.FitnessCenter,
    "pool" to Icons.Rounded.Pool,

    // 6. Giải trí & Công nghệ
    "game" to Icons.Rounded.SportsEsports,
    "movie" to Icons.Rounded.Movie,
    "music" to Icons.Rounded.MusicNote,
    "camera" to Icons.Rounded.CameraAlt,
    "phone" to Icons.Rounded.Smartphone,
    "laptop" to Icons.Rounded.LaptopMac,

    // 7. Tình cảm, Gia đình & Sự kiện
    "love" to Icons.Rounded.Favorite,
    "family" to Icons.Rounded.FamilyRestroom,
    "baby" to Icons.Rounded.ChildFriendly,
    "birthday" to Icons.Rounded.Cake,
    "gift" to Icons.Rounded.CardGiftcard,
    "charity" to Icons.Rounded.VolunteerActivism,
    "pets" to Icons.Rounded.Pets,

    // 8. Sức khỏe, Học tập & Tài chính
    "health" to Icons.Rounded.LocalHospital,
    "edu" to Icons.Rounded.MenuBook,
    "salary" to Icons.Rounded.Payments,
    "invest" to Icons.Rounded.TrendingUp,
    "savings" to Icons.Rounded.Savings,
    "card" to Icons.Rounded.CreditCard,
    "category" to Icons.Rounded.Category,
)

private val CATEGORY_ICON_MAP: Map<String, ImageVector> = CATEGORY_ICON_OPTIONS.toMap()

val Category.icon: ImageVector
    get() {
        if (id == "transfer" || iconKey == "transfer") return Icons.Rounded.SwapHoriz
        val key = if (iconKey != "category") iconKey else id
        return CATEGORY_ICON_MAP[key] ?: Icons.Rounded.Category
    }

val Wallet.icon: ImageVector
    get() = when (iconKey) {
        "cash" -> Icons.Rounded.Payments
        "bank" -> Icons.Rounded.AccountBalance
        else -> Icons.Rounded.AccountBalanceWallet
    }