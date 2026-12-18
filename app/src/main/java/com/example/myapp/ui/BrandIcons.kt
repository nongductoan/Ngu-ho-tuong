package com.example.myapp.ui

// File sinh tự động từ design/soft-icons/export_kt.py (bộ icon bản C). Sửa hình ở gen.py rồi chạy lại.

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapp.ui.theme.AppTheme

/** Cách tô một phần của icon. */
private enum class K { Line, Thick, AccentLine, Accent, Shift, Dot }

private class P(val kind: K, val d: String) {
    val path: Path by lazy { PathParser().parsePathString(d).toPath() }
}

/** Màu của icon: Brand (mặc định), Muted (tab chưa chọn), OnHero (trên thẻ xanh). */
enum class IconTone { Brand, Muted, OnHero }

private val SHAPES: Map<String, List<P>> = mapOf(
    "restaurant" to listOf(
        P(K.AccentLine, "M18.5 4l-2.5 8.5M23 5l-4 7.5"),
        P(K.Accent, "M8.5 15a7.5 4.5 0 0 1 15 0z"),
        P(K.Line, "M5 15h22c0 6.2-4.9 10.5-11 10.5S5 21.2 5 15z"),
        P(K.Line, "M12 28h8"),
    ), // Ăn uống
    "directions_car" to listOf(
        P(K.Shift, "M9.5 14l2.3-4.6a2 2 0 0 1 1.8-1.1h4.8a2 2 0 0 1 1.8 1.1l2.3 4.6z"),
        P(K.Line, "M9 14l2.5-5a2 2 0 0 1 1.8-1.1h5.4a2 2 0 0 1 1.8 1.1L23 14"),
        P(K.Line, "M5 22v-5a3 3 0 0 1 3-3h16a3 3 0 0 1 3 3v5"),
        P(K.Line, "M5 22h22"),
        P(K.Accent, "M7.7 23a2.8 2.8 0 1 0 5.6 0a2.8 2.8 0 1 0 -5.6 0z"),
        P(K.Accent, "M18.7 23a2.8 2.8 0 1 0 5.6 0a2.8 2.8 0 1 0 -5.6 0z"),
        P(K.Dot, "M7.4 18a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z"),
    ), // Di chuyển
    "shopping_bag" to listOf(
        P(K.Shift, "M8 12h16l-1.2 12.5a2 2 0 0 1-2 1.8H11.2a2 2 0 0 1-2-1.8z"),
        P(K.Line, "M7 11h18l-1.3 14a2 2 0 0 1-2 1.8H10.3a2 2 0 0 1-2-1.8z"),
        P(K.Line, "M12 14V9a4 4 0 0 1 8 0v5"),
        P(K.Accent, "M13.4 20a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z"),
    ), // Mua sắm
    "bolt" to listOf(
        P(K.Line, "M9 4h14a3 3 0 0 1 3 3v18a3 3 0 0 1 -3 3h-14a3 3 0 0 1 -3 -3v-18a3 3 0 0 1 3 -3z"),
        P(K.Accent, "M17.5 8l-6 9h4.5l-1.5 7 6-9.5h-4.5z"),
        P(K.Line, "M10 8h2"),
    ), // Hóa đơn
    "local_hospital" to listOf(
        P(K.Shift, "M16 26.5C7 21 5 15.6 6 12.3c1.1-4 6.4-5.4 10-1.4 3.6-4 8.9-2.6 10 1.4 1 3.3-1 8.7-10 14.2z"),
        P(K.Line, "M16 27C6 21 4 15.5 5 12c1.2-4.5 7-6 11-1.6 4-4.4 9.8-2.9 11 1.6 1 3.5-1 9-11 15z"),
        P(K.AccentLine, "M16 13.5v7M12.5 17h7"),
    ), // Sức khỏe
    "menu_book" to listOf(
        P(K.Shift, "M16 9c3-2 7-2.5 11-2v17c-4-.5-8 0-11 2z"),
        P(K.Line, "M16 9c-3-2-7-2.5-11-2v17c4-.5 8 0 11 2 3-2 7-2.5 11-2V7c-4-.5-8 0-11 2z"),
        P(K.Line, "M16 9v17"),
        P(K.AccentLine, "M8.5 12.5h4M8.5 16.5h4"),
    ), // Giáo dục
    "payments" to listOf(
        P(K.Line, "M8 6.5h18a2.5 2.5 0 0 1 2.5 2.5v11"),
        P(K.Shift, "M7 10h15a3 3 0 0 1 3 3v9a3 3 0 0 1 -3 3h-15a3 3 0 0 1 -3 -3v-9a3 3 0 0 1 3 -3z"),
        P(K.Line, "M7 10h15a3 3 0 0 1 3 3v9a3 3 0 0 1 -3 3h-15a3 3 0 0 1 -3 -3v-9a3 3 0 0 1 3 -3z"),
        P(K.Accent, "M10.9 17.5a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0z"),
        P(K.Dot, "M6.9 14a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z"),
        P(K.Dot, "M19.9 21a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z"),
    ), // Lương
    "card_giftcard" to listOf(
        P(K.Shift, "M6 10.5h20a2 2 0 0 1 2 2v1.5a2 2 0 0 1 -2 2h-20a2 2 0 0 1 -2 -2v-1.5a2 2 0 0 1 2 -2z"),
        P(K.Line, "M6 16v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-9"),
        P(K.Line, "M6 10.5h20a2 2 0 0 1 2 2v1.5a2 2 0 0 1 -2 2h-20a2 2 0 0 1 -2 -2v-1.5a2 2 0 0 1 2 -2z"),
        P(K.AccentLine, "M16 10.5V27"),
        P(K.Line, "M16 10.5c-1.5-4.5-6.5-5-6.5-2.3 0 2.3 3.6 2.3 6.5 2.3 2.9 0 6.5 0 6.5-2.3 0-2.7-5-2.2-6.5 2.3"),
    ), // Quà tặng
    "swap_horiz" to listOf(
        P(K.Line, "M6 11h19M20.5 6.5L25 11l-4.5 4.5"),
        P(K.AccentLine, "M26 21H7M11.5 16.5L7 21l4.5 4.5"),
    ), // Chuyển khoản
    "payments_cash" to listOf(
        P(K.Shift, "M6.5 8.5h19a3 3 0 0 1 3 3v9a3 3 0 0 1 -3 3h-19a3 3 0 0 1 -3 -3v-9a3 3 0 0 1 3 -3z"),
        P(K.Line, "M6 8h20a3 3 0 0 1 3 3v10a3 3 0 0 1 -3 3h-20a3 3 0 0 1 -3 -3v-10a3 3 0 0 1 3 -3z"),
        P(K.Accent, "M12 16a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z"),
        P(K.Dot, "M6.4 12a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z"),
        P(K.Dot, "M23.4 20a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z"),
    ), // Tiền mặt
    "account_balance" to listOf(
        P(K.Shift, "M5 12L16 5.6 27 12z"),
        P(K.Line, "M4 12.5L16 5l12 7.5z"),
        P(K.Line, "M8 16v7M13 16v7M19 16v7M24 16v7"),
        P(K.Line, "M4 27h24"),
        P(K.Accent, "M14.4 9.8a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z"),
    ), // Ngân hàng
    "account_balance_wallet" to listOf(
        P(K.Line, "M6 9.5V8a3 3 0 0 1 3-3h13v4.5"),
        P(K.Shift, "M7.5 9.5h17.0a3.5 3.5 0 0 1 3.5 3.5v10.5a3.5 3.5 0 0 1 -3.5 3.5h-17.0a3.5 3.5 0 0 1 -3.5 -3.5v-10.5a3.5 3.5 0 0 1 3.5 -3.5z"),
        P(K.Line, "M7.5 9.5h17.0a3.5 3.5 0 0 1 3.5 3.5v10.5a3.5 3.5 0 0 1 -3.5 3.5h-17.0a3.5 3.5 0 0 1 -3.5 -3.5v-10.5a3.5 3.5 0 0 1 3.5 -3.5z"),
        P(K.Accent, "M28 14.5h-5.5a3.7 3.7 0 0 0 0 7.4H28z"),
        P(K.Dot, "M21.6 18.2a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z"),
    ), // Ví điện tử
    "category" to listOf(
        P(K.Line, "M5 10a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z"),
        P(K.Accent, "M22 4.5l5.5 9.5h-11z"),
        P(K.Line, "M7.5 18h5.0a2.5 2.5 0 0 1 2.5 2.5v5.0a2.5 2.5 0 0 1 -2.5 2.5h-5.0a2.5 2.5 0 0 1 -2.5 -2.5v-5.0a2.5 2.5 0 0 1 2.5 -2.5z"),
        P(K.Shift, "M17 23a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z"),
        P(K.Line, "M17 23a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z"),
    ), // Danh mục
    "savings" to listOf(
        P(K.Accent, "M14.4 4.6a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0z"),
        P(K.Shift, "M6.5 17c0-4.7 4.2-7.5 9.5-7.5s9.5 2.8 9.5 7.5c0 2.4-1.1 4.3-2.9 5.7V25h-3v-1.8h-7.2V25H9.4v-2.3c-1.8-1.4-2.9-3.3-2.9-5.7z"),
        P(K.Line, "M6 17c0-5 4.5-8 10-8s10 3 10 8c0 2.5-1.2 4.5-3 6v3h-3.5v-2h-7v2H9v-3c-1.8-1.5-3-3.5-3-6z"),
        P(K.Line, "M13 13h5"),
        P(K.Dot, "M20.3 15.5a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0z"),
        P(K.Line, "M26 17h2"),
    ), // Kế hoạch
    "flag" to listOf(
        P(K.Accent, "M8 5.5h14.5l-3 4.8 3 4.8H8z"),
        P(K.Line, "M8 5h15l-3 5 3 5H8"),
        P(K.Line, "M8 28V4"),
    ), // Mục tiêu
    "lock" to listOf(
        P(K.Line, "M10.5 14v-3.5a5.5 5.5 0 0 1 11 0V14"),
        P(K.Shift, "M10.0 14h12.0a3.5 3.5 0 0 1 3.5 3.5v6.5a3.5 3.5 0 0 1 -3.5 3.5h-12.0a3.5 3.5 0 0 1 -3.5 -3.5v-6.5a3.5 3.5 0 0 1 3.5 -3.5z"),
        P(K.Line, "M10.0 14h12.0a3.5 3.5 0 0 1 3.5 3.5v6.5a3.5 3.5 0 0 1 -3.5 3.5h-12.0a3.5 3.5 0 0 1 -3.5 -3.5v-6.5a3.5 3.5 0 0 1 3.5 -3.5z"),
        P(K.AccentLine, "M16 19v3.5"),
    ), // Bảo mật
    "dark_mode" to listOf(
        P(K.Shift, "M19.5 5.5a10.5 10.5 0 1 0 8 14.5 8.6 8.6 0 0 1-8-14.5z"),
        P(K.Line, "M19.5 5a11 11 0 1 0 8.5 15 9 9 0 0 1-8.5-15z"),
        P(K.Accent, "M25 4l1 2.5 2.5 1-2.5 1-1 2.5-1-2.5-2.5-1 2.5-1z"),
    ), // Giao diện tối
    "fingerprint" to listOf(
        P(K.Line, "M7 20c.8-2.3.8-5 .8-7a8.2 8.2 0 0 1 16.4 0v3"),
        P(K.AccentLine, "M12.5 26c1.4-2.3 2-5 2-9.5a1.5 1.5 0 0 1 3 0c0 5-.8 8.4-2.7 11"),
        P(K.Line, "M21 26.5c1-2.2 1.6-4.6 1.6-7.5"),
        P(K.Line, "M11.2 21.5c.5-1.8.6-3.4.6-5"),
    ), // Vân tay
    "repeat" to listOf(
        P(K.Line, "M6 16A10 10 0 0 1 23 9M23.5 4v5.5H18"),
        P(K.AccentLine, "M26 16a10 10 0 0 1-17 7M8.5 28v-5.5H14"),
    ), // Định kỳ
    "group" to listOf(
        P(K.Accent, "M18.9 11.5a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0z"),
        P(K.AccentLine, "M19.5 19.5a7 7 0 0 1 9 6.5"),
        P(K.Shift, "M7.5 11a4.5 4.5 0 1 0 9.0 0a4.5 4.5 0 1 0 -9.0 0z"),
        P(K.Line, "M7.5 11a4.5 4.5 0 1 0 9.0 0a4.5 4.5 0 1 0 -9.0 0z"),
        P(K.Line, "M4 26.5a8 8 0 0 1 16 0"),
    ), // Nhóm
    "document_scanner" to listOf(
        P(K.Line, "M5 10V7.5A2.5 2.5 0 0 1 7.5 5H10M22 5h2.5A2.5 2.5 0 0 1 27 7.5V10M27 22v2.5a2.5 2.5 0 0 1-2.5 2.5H22M10 27H7.5A2.5 2.5 0 0 1 5 24.5V22"),
        P(K.Line, "M11 10.5h10M11 21.5h7"),
        P(K.AccentLine, "M4 16h24"),
    ), // Quét hóa đơn
    "bar_chart" to listOf(
        P(K.Line, "M6.8 17h1.9a1.8 1.8 0 0 1 1.8 1.8v6.4a1.8 1.8 0 0 1 -1.8 1.8h-1.9a1.8 1.8 0 0 1 -1.8 -1.8v-6.4a1.8 1.8 0 0 1 1.8 -1.8z"),
        P(K.Accent, "M15.05 11h1.9a1.8 1.8 0 0 1 1.8 1.8v12.4a1.8 1.8 0 0 1 -1.8 1.8h-1.9a1.8 1.8 0 0 1 -1.8 -1.8v-12.4a1.8 1.8 0 0 1 1.8 -1.8z"),
        P(K.Line, "M15.05 11h1.9a1.8 1.8 0 0 1 1.8 1.8v12.4a1.8 1.8 0 0 1 -1.8 1.8h-1.9a1.8 1.8 0 0 1 -1.8 -1.8v-12.4a1.8 1.8 0 0 1 1.8 -1.8z"),
        P(K.Line, "M23.3 5h1.9a1.8 1.8 0 0 1 1.8 1.8v18.4a1.8 1.8 0 0 1 -1.8 1.8h-1.9a1.8 1.8 0 0 1 -1.8 -1.8v-18.4a1.8 1.8 0 0 1 1.8 -1.8z"),
    ), // Báo cáo
    "notifications" to listOf(
        P(K.Shift, "M16 5a6.5 6.5 0 0 1 6.5 6.5v5l2.2 3.6H7.3l2.2-3.6v-5A6.5 6.5 0 0 1 16 5z"),
        P(K.Line, "M16 4a7 7 0 0 1 7 7v5l2.5 4a1 1 0 0 1-.9 1.5H7.4a1 1 0 0 1-.9-1.5L9 16v-5a7 7 0 0 1 7-7z"),
        P(K.AccentLine, "M12.8 25.5a3.3 3.3 0 0 0 6.4 0"),
    ), // Thông báo
    "settings" to listOf(
        P(K.Thick, "M24.00 16.00L26.60 16.00M21.66 21.66L23.50 23.50M16.00 24.00L16.00 26.60M10.34 21.66L8.50 23.50M8.00 16.00L5.40 16.00M10.34 10.34L8.50 8.50M16.00 8.00L16.00 5.40M21.66 10.34L23.50 8.50"),
        P(K.Shift, "M7.800000000000001 16a8.2 8.2 0 1 0 16.4 0a8.2 8.2 0 1 0 -16.4 0z"),
        P(K.Line, "M7.800000000000001 16a8.2 8.2 0 1 0 16.4 0a8.2 8.2 0 1 0 -16.4 0z"),
        P(K.Accent, "M12.6 16a3.4 3.4 0 1 0 6.8 0a3.4 3.4 0 1 0 -6.8 0z"),
    ), // Cài đặt
    "home" to listOf(
        P(K.Shift, "M6 14.5L16 6.5l10 8V25a1.5 1.5 0 0 1-1.5 1.5H7.5A1.5 1.5 0 0 1 6 25z"),
        P(K.Line, "M5 14L16 5l11 9v11a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2z"),
        P(K.Accent, "M14.5 19h3.0a1.5 1.5 0 0 1 1.5 1.5v5.0a1.5 1.5 0 0 1 -1.5 1.5h-3.0a1.5 1.5 0 0 1 -1.5 -1.5v-5.0a1.5 1.5 0 0 1 1.5 -1.5z"),
    ), // Tổng quan
    "report" to listOf(
        P(K.Line, "M5 5v20a2 2 0 0 0 2 2h20"),
        P(K.AccentLine, "M10 21l5-6 4 3 7-9"),
        P(K.Accent, "M24 9a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z"),
    ), // Báo cáo
    "receipt_long" to listOf(
        P(K.Shift, "M8.5 4.5h15V27l-2.6-1.8-2.6 1.8-2.3-1.8-2.3 1.8-2.6-1.8-2.6 1.8z"),
        P(K.Line, "M8 4h16v24l-3-2-2.7 2-2.3-2-2.3 2-2.7-2-3 2z"),
        P(K.AccentLine, "M12 10h8M12 15h8M12 20h5"),
    ), // Giao dịch
    "group_nav" to listOf(
        P(K.Accent, "M18.9 11.5a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0z"),
        P(K.AccentLine, "M19.5 19.5a7 7 0 0 1 9 6.5"),
        P(K.Line, "M7.5 11a4.5 4.5 0 1 0 9.0 0a4.5 4.5 0 1 0 -9.0 0z"),
        P(K.Line, "M4 26.5a8 8 0 0 1 16 0"),
    ), // Nhóm
    "person" to listOf(
        P(K.Shift, "M11 11a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z"),
        P(K.Line, "M11 11a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z"),
        P(K.Line, "M6 27a10 10 0 0 1 20 0"),
        P(K.Accent, "M22.3 7a2.2 2.2 0 1 0 4.4 0a2.2 2.2 0 1 0 -4.4 0z"),
    ), // Tài khoản
)

/** Khóa icon bản C cho một ImageVector Material đang dùng trong app; null nếu bộ mới chưa có. */
fun brandKeyOf(icon: ImageVector): String? = when (icon) {
    Icons.Rounded.Restaurant -> "restaurant"
    Icons.Rounded.DirectionsCar -> "directions_car"
    Icons.Rounded.ShoppingBag -> "shopping_bag"
    Icons.Rounded.Bolt -> "bolt"
    Icons.Rounded.LocalHospital -> "local_hospital"
    Icons.Rounded.MenuBook, Icons.AutoMirrored.Rounded.MenuBook -> "menu_book"
    Icons.Rounded.Payments -> "payments"
    Icons.Rounded.CardGiftcard -> "card_giftcard"
    Icons.Rounded.SwapHoriz -> "swap_horiz"
    Icons.Rounded.AccountBalance -> "account_balance"
    Icons.Rounded.AccountBalanceWallet -> "account_balance_wallet"
    Icons.Rounded.Category -> "category"
    Icons.Rounded.Savings -> "savings"
    Icons.Rounded.Flag -> "flag"
    Icons.Rounded.Lock -> "lock"
    Icons.Rounded.DarkMode -> "dark_mode"
    Icons.Rounded.Fingerprint -> "fingerprint"
    Icons.Rounded.Repeat -> "repeat"
    Icons.Rounded.Groups, Icons.Rounded.Group -> "group"
    Icons.Rounded.DocumentScanner -> "document_scanner"
    Icons.Rounded.BarChart -> "bar_chart"
    Icons.Rounded.Notifications -> "notifications"
    Icons.Rounded.Settings -> "settings"
    Icons.Rounded.Home -> "home"
    Icons.AutoMirrored.Rounded.ShowChart -> "report"
    Icons.AutoMirrored.Rounded.ReceiptLong, Icons.Rounded.Receipt -> "receipt_long"
    Icons.Rounded.Person -> "person"
    else -> null
}

/**
 * Icon nét bản C trên lưới 32: nét xanh đậm, mảng nhấn màu primary, lớp nhạt lệch xuống phải.
 * Mọi màu lấy từ theme nên tự đổi theo chế độ sáng/tối.
 */
@Composable
fun BrandIcon(key: String, size: Dp = 24.dp, tone: IconTone = IconTone.Brand, modifier: Modifier = Modifier) {
    val shapes = SHAPES[key] ?: return
    val c = AppTheme.colors
    val ink: Color
    val accent: Color
    val shift: Color
    val shifted: Boolean
    when (tone) {
        IconTone.Brand -> {
            ink = c.onDeep; accent = c.primary
            shift = lerp(c.primaryDeep, c.secondary, if (c.isDark) 0.25f else 0.45f); shifted = true
        }
        IconTone.Muted -> {
            ink = c.textMuted; accent = c.textMuted.copy(alpha = 0.75f); shift = c.containerHigh; shifted = false
        }
        IconTone.OnHero -> {
            ink = c.onHero; accent = c.onHero.copy(alpha = 0.8f); shift = c.onHero.copy(alpha = 0.22f); shifted = false
        }
    }
    Canvas(modifier.size(size)) {
        scale(this.size.width / 32f, pivot = Offset.Zero) {
            val line = Stroke(2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            for (p in shapes) when (p.kind) {
                K.Shift -> translate(if (shifted) 1.8f else 0f, if (shifted) 1.8f else 0f) { drawPath(p.path, shift) }
                K.Line -> drawPath(p.path, ink, style = line)
                K.Thick -> drawPath(p.path, ink, style = Stroke(4.6f, cap = StrokeCap.Round))
                K.AccentLine -> drawPath(p.path, accent, style = line)
                K.Accent -> drawPath(p.path, accent)
                K.Dot -> drawPath(p.path, ink)
            }
        }
    }
}

/** Ô tròn nền primaryDeep chứa icon bản C (icon chiếm 56% ô). */
@Composable
fun IconTile(key: String, size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).clip(CircleShape).background(AppTheme.colors.primaryDeep), contentAlignment = Alignment.Center) {
        BrandIcon(key, size * 0.56f)
    }
}
