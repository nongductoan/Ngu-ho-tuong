package com.example.myapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.myapp.R

/**
 * Phông Be Vietnam Pro (SIL OFL): thiết kế riêng cho tiếng Việt, dấu rõ, nét gọn.
 * Chọn vì hợp tính cách "tin cậy, gọn, nghiêm túc" và hiển thị dấu chồng ổn định.
 * Chỉ đóng gói 3 độ đậm đang dùng: 400, 600, 700.
 */
val BrandFont = FontFamily(
    Font(R.font.be_vietnam_pro_regular, FontWeight.Normal),
    Font(R.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
    Font(R.font.be_vietnam_pro_bold, FontWeight.Bold),
)

private val base = Typography() // chỉ lấy cỡ chữ M3 làm điểm xuất phát

private fun TextStyle.brand(weight: FontWeight? = null, lineHeight: TextUnit = this.lineHeight) =
    copy(fontFamily = BrandFont, fontWeight = weight ?: fontWeight, lineHeight = lineHeight)

/** Typography M3 cho các thành phần Material (ô nhập, thanh điều hướng, hộp thoại...). */
val Typography = Typography(
    displayLarge = base.displayLarge.brand(FontWeight.Bold),
    displayMedium = base.displayMedium.brand(FontWeight.Bold),
    displaySmall = base.displaySmall.brand(FontWeight.SemiBold),
    headlineLarge = base.headlineLarge.brand(FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.brand(FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.brand(FontWeight.SemiBold),
    titleLarge = base.titleLarge.brand(FontWeight.SemiBold),
    titleMedium = base.titleMedium.brand(FontWeight.SemiBold),
    titleSmall = base.titleSmall.brand(FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.brand(lineHeight = 26.sp),   // dòng cao hơn mặc định để dấu tiếng Việt không chạm nhau
    bodyMedium = base.bodyMedium.brand(lineHeight = 22.sp),
    bodySmall = base.bodySmall.brand(lineHeight = 18.sp),
    labelLarge = base.labelLarge.brand(FontWeight.SemiBold),
    labelMedium = base.labelMedium.brand(FontWeight.SemiBold),
    labelSmall = base.labelSmall.brand(FontWeight.SemiBold),
)

/** Thang chữ dùng trong app, ánh xạ sang các vai trò M3. Số tiền dùng chữ số cùng độ rộng (tnum) để cột số thẳng hàng. */
object AppType {
    private val family = BrandFont
    private const val tnum = "tnum"
    /** Display small (số tiền khi nhập). */
    val amountXL = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 40.sp, lineHeight = 48.sp, fontFeatureSettings = tnum)
    /** Số dư ở thẻ nổi bật. */
    val amountL = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp, fontFeatureSettings = tnum)
    /** Headline medium (tiêu đề lớn của màn). */
    val headline = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 38.sp)
    /** Title large (top app bar). */
    val titleScreen = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp)
    /** Title medium (tiêu đề mục, thẻ). */
    val titleCard = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.1.sp)
    /** Body large (dòng chính của danh sách). */
    val bodyStrong = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp, letterSpacing = 0.1.sp)
    /** Body medium. */
    val body = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.1.sp)
    /** Title small (số tiền trong danh sách, chữ nhấn). */
    val bodyBold = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 22.sp, fontFeatureSettings = tnum)
    /** Label large cỡ nút lớn 56dp. */
    val button = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.1.sp)
    /** Body small (dòng phụ). */
    val label = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp)
    /** Label medium (nhãn chip, nav). */
    val labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp)
    /** Label large (chip, nút nhỏ, segmented). */
    val labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp)
    /** Nhãn phụ nhỏ nhất, vẫn giữ 12sp để đạt chuẩn chữ nội dung. */
    val caption = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp)
}
