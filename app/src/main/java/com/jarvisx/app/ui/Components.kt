package com.jarvisx.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlowCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Panel)
            .border(1.dp, Cyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) { content() }
}

@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Cyan else Panel)
            .border(1.dp, Cyan.copy(alpha = 0.5f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.Black else Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ModeSelector(mode: String, onChange: (String) -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Panel)
            .border(1.dp, Cyan.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(4.dp)
    ) {
        listOf("online" to "🌐 Online", "offline" to "📴 Offline").forEach { (k, label) ->
            val sel = mode == k
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (sel) Cyan else Color.Transparent)
                    .clickable { onChange(k) }
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    label,
                    color = if (sel) Color.Black else Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
