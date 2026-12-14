package com.example.myapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Thang chữ M3 mặc định (Roboto, font hệ thống Android, hỗ trợ tiếng Việt). */
val Typography = Typography()

/** Thang chữ dùng trong app, ánh xạ sang các vai trò M3. */
object AppType {
    private val family = FontFamily.Default
    /** Display small (số tiền khi nhập). */
    val amountXL = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 45.sp, lineHeight = 52.sp)
    /** Display small, đậm vừa (số dư). */
    val amountL = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 36.sp, lineHeight = 44.sp)
    /** Headline medium (tiêu đề lớn của màn). */
    val headline = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 36.sp)
    /** Title large (top app bar). */
    val titleScreen = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 22.sp, lineHeight = 28.sp)
    /** Title medium (tiêu đề mục, thẻ). */
    val titleCard = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp)
    /** Body large (dòng chính của danh sách). */
    val bodyStrong = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp)
    /** Body medium. */
    val body = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp)
    /** Title small (số tiền trong danh sách, chữ nhấn). */
    val bodyBold = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp)
    /** Label large cỡ nút lớn 56dp. */
    val button = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp)
    /** Body small (dòng phụ). */
    val label = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp)
    /** Label medium (nhãn chip, nav). */
    val labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp)
    /** Label large (chip, nút nhỏ, segmented). */
    val labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp)
    /** Label small. */
    val caption = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp)
}
