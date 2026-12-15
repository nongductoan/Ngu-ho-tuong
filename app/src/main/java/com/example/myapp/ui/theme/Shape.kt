package com.example.myapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Thang bo góc mềm (theo ảnh tham chiếu): thẻ 20-24dp, nút và ô tìm kiếm dạng viên thuốc. Phần tử càng lớn hoặc càng nổi thì bo càng nhiều.
 * extraSmall: chip nhỏ | small: nút nhỏ | medium: ô nhập, ô biểu tượng |
 * large: thẻ, FAB | extraLarge: thẻ nổi bật (số dư), hộp thoại.
 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)
