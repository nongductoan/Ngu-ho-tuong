package com.example.myapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.example.myapp.R
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.draw.clipToBounds
import com.example.myapp.ui.theme.AppTheme
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Phần đầu màn đăng nhập theo thiết kế Figma (khung 270 × 238,5, tỉ lệ 360 × 318 dp).
 * Mọi kích thước đo theo "đơn vị thiết kế" u = chiều rộng / 270 để co giãn theo màn hình.
 */
@Composable
fun LoginHero(modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    val c = AppTheme.colors
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val u = maxWidth / 270f
        Box(Modifier.fillMaxWidth().height(u * 238.5f).clipToBounds()) {
            Canvas(Modifier.matchParentSize()) {
                drawHeroBackground(c.hero, c.heroEnd)
                drawRings()
                drawGlowDisc()
                drawWave(c.bg)
            }
            HeroIllustration(u)
            HeroSparkles(u)
            HeroCoins(u)
            if (onBack != null) HeroBackButton(u, onBack)
        }
    }
}

/** Nền gradient xanh 162° kèm ba vệt sáng tròn như thiết kế. */
private fun DrawScope.drawHeroBackground(start: Color, end: Color) {
    val s = size.width / 270f
    val angle = Math.toRadians(162.18)
    val dx = sin(angle).toFloat()
    val dy = (-cos(angle)).toFloat()
    val half = (abs(size.width * dx) + abs(size.height * dy)) / 2f
    val mid = Offset(size.width / 2f, size.height / 2f)
    drawRect(
        Brush.linearGradient(
            0.085f to start, 0.915f to end,
            start = Offset(mid.x - dx * half, mid.y - dy * half),
            end = Offset(mid.x + dx * half, mid.y + dy * half),
        ),
    )
    glow(Color(0xFF14389F).copy(alpha = 0.65f), Offset(108f * s, 238.5f * s), 158.6f * s)
    glow(Color(0xFF7896FF).copy(alpha = 0.55f), Offset(259.2f * s, 104.94f * s), 140f * s)
    glow(Color(0xFF60BEFF).copy(alpha = 0.55f), Offset(32.4f * s, 42.93f * s), 141.6f * s)
}

private fun DrawScope.glow(color: Color, center: Offset, radius: Float) {
    drawRect(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = center, radius = radius))
}

// Hai lớp sóng ở chân phần đầu (khung 270 × 52,5 đặt tại y = 188,25 của thiết kế).
private val WaveBack = PathParser()
    .parsePathString("M0 25.5C45 2.99999 90 5.99999 142.5 22.5C195 39 232.5 43.5 270 16.5V52.5H0V25.5Z").toPath()
private val WaveFront = PathParser()
    .parsePathString("M0 36C52.5 16.5 97.5 22.5 150 36C202.5 49.5 232.5 49.5 270 30V52.5H0V36Z").toPath()

/** Lớp sóng sau mờ trắng 16%, lớp sóng trước trùng màu nền để phần đầu "chảy" vào thân trang. */
private fun DrawScope.drawWave(background: Color) {
    val s = size.width / 270f
    withTransform({
        translate(0f, 188.25f * s)
        scale(s, s, pivot = Offset.Zero)
    }) {
        drawPath(WaveBack, Color.White.copy(alpha = 0.16f))
        drawPath(WaveFront, background)
    }
}

/** Hai vòng tròn đồng tâm sau minh họa: vòng ngoài nét đứt, vòng trong nét liền (tâm tại 135; 112,5). */
private fun DrawScope.drawRings() {
    val s = size.width / 270f
    val center = Offset(135f * s, 112.5f * s)
    drawCircle(
        Color.White.copy(alpha = 0.16f), radius = 91.5f * s, center = center,
        style = Stroke(width = 0.6f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.4f * s, 2.4f * s))),
    )
    drawCircle(Color.White.copy(alpha = 0.22f), radius = 72.375f * s, center = center, style = Stroke(width = 0.6f * s))
}

/** Đĩa sáng mờ (đường kính 120) nằm sau nhóm nhân vật, đậm ở tâm và nhạt dần ra mép. */
private fun DrawScope.drawGlowDisc() {
    val s = size.width / 270f
    val center = Offset(135f * s, 112.5f * s)
    drawCircle(
        Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.3f), Color.White.copy(alpha = 0.1f)),
            center = center, radius = 60f * s,
        ),
        radius = 60f * s, center = center,
    )
}

/** Năm bạn quanh đồng xu: ảnh 117,96 × 102,56 đặt tại (76,02; 62,92), có bóng xanh đậm phía dưới. */
@Composable
private fun HeroIllustration(u: Dp) {
    Box(
        Modifier.offset(u * (135f - 55.247f), u * (111f - 55.247f)).size(u * 110.494f)
            .shadow(u * 10f, CircleShape, ambientColor = Color.Transparent, spotColor = Color(0xFF0A1E64).copy(alpha = 0.38f))
            .background(Color(0xFFDCE7FE), CircleShape),
    )
    Image(
        painterResource(R.drawable.login_crew), contentDescription = null,
        modifier = Modifier.offset(u * 76.02f, u * 62.92f).size(u * 117.964f, u * 102.557f),
    )
}

/** Hai ngôi sao lấp lánh trắng (9 và 7,5) hai bên nhóm nhân vật. */
@Composable
private fun HeroSparkles(u: Dp) {
    Image(painterResource(R.drawable.login_sparkle), null, Modifier.offset(u * 69f, u * 55.5f).size(u * 9f))
    Image(painterResource(R.drawable.login_sparkle), null, Modifier.offset(u * 202.5f, u * 123f).size(u * 7.5f))
}

/** Ba đồng xu vàng nổi (19,5 / 13,5 / 10,5) với bóng xanh đậm nhẹ. */
@Composable
private fun HeroCoins(u: Dp) {
    Coin(u, x = 34.5f, y = 88.5f, size = 19.5f)
    Coin(u, x = 222f, y = 69f, size = 13.5f)
    Coin(u, x = 229.5f, y = 160.5f, size = 10.5f)
}

@Composable
private fun Coin(u: Dp, x: Float, y: Float, size: Float) {
    Image(
        painterResource(R.drawable.login_coin), null,
        Modifier.offset(u * x, u * y).size(u * size)
            .shadow(u * (size / 6f), CircleShape, ambientColor = Color.Transparent, spotColor = Color(0xFF0A1E64).copy(alpha = 0.28f)),
    )
}

/** Nút quay lại tròn 30 mờ trắng 16% ở góc trên trái, chỉ hiện khi có màn trước để quay về. */
@Composable
private fun HeroBackButton(u: Dp, onBack: () -> Unit) {
    Box(
        Modifier.offset(u * 12f, u * 27f).size(u * 30f).clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClickLabel = "Quay lại", role = Role.Button, onClick = onBack),
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(R.drawable.login_ic_back), "Quay lại", Modifier.size(u * 16.5f))
    }
}
