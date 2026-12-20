package com.jarvisx.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

@Composable
fun AiOrb(modifier: Modifier = Modifier, active: Boolean = false) {
    val t = rememberInfiniteTransition(label = "orb")
    val spin by t.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(if (active) 2500 else 7000, easing = LinearEasing)),
        label = "spin"
    )
    val pulse by t.animateFloat(
        0.88f, 1f,
        infiniteRepeatable(
            tween(if (active) 600 else 1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulse"
    )
    Canvas(modifier.aspectRatio(1f)) {
        val r = size.minDimension / 2f

        fun ring(inset: Float, start: Float, sweep: Float, w: Float, color: Color) {
            drawArc(
                color, start, sweep, false,
                Offset(inset, inset),
                Size(size.width - 2 * inset, size.height - 2 * inset),
                style = Stroke(w, cap = StrokeCap.Round)
            )
        }

        drawCircle(
            Brush.radialGradient(listOf(Cyan.copy(alpha = 0.35f), Color.Transparent), center = center, radius = r),
            radius = r * pulse
        )
        rotate(spin) {
            ring(r * 0.12f, 0f, 110f, 6f, Cyan)
            ring(r * 0.12f, 180f, 110f, 6f, Cyan)
        }
        rotate(-spin * 1.4f) {
            ring(r * 0.30f, 40f, 80f, 4f, Blue)
            ring(r * 0.30f, 220f, 80f, 4f, Blue)
        }
        drawCircle(Cyan.copy(alpha = 0.25f), r * 0.55f, style = Stroke(2f))
        drawCircle(
            Brush.radialGradient(
                listOf(Color.White, Cyan, Blue.copy(alpha = 0f)),
                center = center, radius = r * 0.4f * pulse
            ),
            radius = r * 0.4f * pulse
        )
    }
}
