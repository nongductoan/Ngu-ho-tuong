package com.example.myapp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Token màu Material 3, sinh từ màu thương hiệu #0E7C66 (xem design/android-m3).
 * Các tên cũ (bg, surface, text, primaryTint...) được giữ để màn hình cũ vẫn dùng được,
 * nhưng nay trỏ tới vai trò M3 tương ứng.
 */
data class AppColors(
    // Nền và bề mặt
    val bg: Color,                 // M3 surface: nền màn hình
    val surface: Color,            // M3 surface (trùng bg)
    val card: Color,               // surfaceContainerLow: thẻ
    val container: Color,          // surfaceContainer: thanh điều hướng, thẻ nhấn
    val containerHigh: Color,      // surfaceContainerHigh: ô tìm kiếm, dialog
    val containerHighest: Color,   // surfaceContainerHighest
    val containerLowest: Color,    // surfaceContainerLowest
    val outline: Color,            // outlineVariant: đường kẻ, viền nhạt
    val outlineStrong: Color,      // outline: viền ô nhập, viền nút
    val text: Color,               // onSurface
    val textMuted: Color,          // onSurfaceVariant
    // Màu chính
    val primary: Color, val onPrimary: Color,
    val primaryDeep: Color, val onDeep: Color,         // primaryContainer: thẻ số dư, thẻ nổi bật
    val primaryTint: Color, val onTint: Color,         // secondaryContainer: chỉ báo nav, nút tonal, chip chọn
    val secondary: Color,
    val tertiary: Color, val tertiaryContainer: Color, val onTertiaryContainer: Color,
    // Trạng thái
    val expense: Color,                                // error
    val errorContainer: Color, val onErrorContainer: Color,
    val warningBg: Color, val warningText: Color, val warningBar: Color,
    val info: Color, val accent1: Color, val accent2: Color,
    val inverseSurface: Color, val inverseOnSurface: Color,
    val isDark: Boolean,
)

val LightAppColors = AppColors(
    bg = Color(0xFFF5FBF7), surface = Color(0xFFF5FBF7),
    card = Color(0xFFEFF5F1), container = Color(0xFFE9EFEC), containerHigh = Color(0xFFE4EAE6),
    containerHighest = Color(0xFFDEE4E0), containerLowest = Color(0xFFFFFFFF),
    outline = Color(0xFFBFC9C4), outlineStrong = Color(0xFF6F7975),
    text = Color(0xFF171D1B), textMuted = Color(0xFF3F4945),
    primary = Color(0xFF006B58), onPrimary = Color(0xFFFFFFFF),
    primaryDeep = Color(0xFFA6F2DA), onDeep = Color(0xFF00513F),
    primaryTint = Color(0xFFCDE8DD), onTint = Color(0xFF334B43),
    secondary = Color(0xFF4A635A),
    tertiary = Color(0xFF406376), tertiaryContainer = Color(0xFFC4E7FF), onTertiaryContainer = Color(0xFF284B5D),
    expense = Color(0xFFBA1A1A), errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF93000A),
    warningBg = Color(0xFFFFDEA8), warningText = Color(0xFF5E4200), warningBar = Color(0xFF7A5900),
    info = Color(0xFF406376), accent1 = Color(0xFF4A635A), accent2 = Color(0xFF7A5900),
    inverseSurface = Color(0xFF2B3230), inverseOnSurface = Color(0xFFECF2EE),
    isDark = false,
)

val DarkAppColors = AppColors(
    bg = Color(0xFF0F1513), surface = Color(0xFF0F1513),
    card = Color(0xFF171D1B), container = Color(0xFF1B211F), containerHigh = Color(0xFF252B29),
    containerHighest = Color(0xFF303634), containerLowest = Color(0xFF0A0F0E),
    outline = Color(0xFF3F4945), outlineStrong = Color(0xFF89938F),
    text = Color(0xFFDEE4E0), textMuted = Color(0xFFBFC9C4),
    primary = Color(0xFF84D6BD), onPrimary = Color(0xFF00382D),
    primaryDeep = Color(0xFF005142), onDeep = Color(0xFFA0F2D8),
    primaryTint = Color(0xFF334B43), onTint = Color(0xFFCDE8DD),
    secondary = Color(0xFFB1CCC1),
    tertiary = Color(0xFFA8CBE2), tertiaryContainer = Color(0xFF284B5D), onTertiaryContainer = Color(0xFFC4E7FF),
    expense = Color(0xFFFFB4AB), errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    warningBg = Color(0xFF5E4200), warningText = Color(0xFFFFDEA8), warningBar = Color(0xFFF4BE48),
    info = Color(0xFFA8CBE2), accent1 = Color(0xFFB1CCC1), accent2 = Color(0xFFF4BE48),
    inverseSurface = Color(0xFFDEE4E0), inverseOnSurface = Color(0xFF2B3230),
    isDark = true,
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

object AppTheme {
    val colors: AppColors
        @Composable get() = LocalAppColors.current
}
