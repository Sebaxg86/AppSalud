package com.sebaxg86.appsalud.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.ui.theme.Cyan
import com.sebaxg86.appsalud.ui.theme.Paper

@Composable
fun BreathingArt(icon: ImageVector, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "respiración")
    val breath by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse),
        label = "radio"
    )

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.45f * breath
            drawCircle(Brush.radialGradient(listOf(Cyan.copy(alpha = 0.28f), Cyan.copy(alpha = 0f)), radius = radius))
            for (ring in 1..3) {
                drawCircle(
                    color = Cyan.copy(alpha = 0.35f - ring * 0.06f),
                    radius = radius * (0.48f + ring * 0.17f),
                    style = Stroke(1.dp.toPx())
                )
            }
            drawCircle(Cyan, 3.dp.toPx(), center + Offset(radius * 0.82f, -radius * 0.60f))
            drawCircle(Paper.copy(alpha = 0.7f), 2.dp.toPx(), center + Offset(-radius * 0.76f, radius * 0.38f))
        }

        Surface(color = Paper.copy(alpha = 0.13f), shape = CircleShape) {
            Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, Modifier.size(34.dp), tint = Paper)
            }
        }
    }
}
