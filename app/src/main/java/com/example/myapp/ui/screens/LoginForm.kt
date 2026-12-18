package com.example.myapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.ui.theme.AppTheme
import com.example.myapp.ui.theme.AppType

/** Tiêu đề giữa trang: "Chào bạn trở lại" đậm 25sp và dòng phụ 13sp (18,75 / 9,75 của thiết kế ×4/3). */
@Composable
fun LoginTitle(modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Column(
        modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            "Chào bạn trở lại",
            style = AppType.headline.copy(fontSize = 25.sp, lineHeight = 33.sp),
            color = c.text, textAlign = TextAlign.Center,
        )
        Text(
            "Đăng nhập để tiếp tục",
            style = AppType.body.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = c.textMuted, textAlign = TextAlign.Center,
        )
    }
}
