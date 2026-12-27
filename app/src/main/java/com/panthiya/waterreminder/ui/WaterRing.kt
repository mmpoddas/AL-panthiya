package com.panthiya.waterreminder.ui

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WaterRing(progress: Float, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "water")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 2600, easing = LinearEasing)),
        label = "phase"
    )

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val stroke = 16.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f - stroke / 2f
        val inner = radius - stroke / 2f
        val clamped = progress.coerceIn(0f, 1f)

        // Track ring
        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = radius,
            center = center,
            style = Stroke(stroke)
        )

        // Water inside the ring
        if (clamped > 0f) {
            val level = center.y + inner - clamped * inner * 2f
            val circlePath = Path().apply {
                addOval(Rect(center.x - inner, center.y - inner, center.x + inner, center.y + inner))
            }
            clipPath(circlePath) {
                drawWave(
                    center = center,
                    inner = inner,
                    level = level,
                    phase = phase,
                    waveHeight = 7.dp.toPx(),
                    topColor = Color(0xFF29B6F6).copy(alpha = 0.35f),
                    bottomColor = Color(0xFF1565C0).copy(alpha = 0.45f),
                    phaseOffset = 0.45f
                )
                drawWave(
                    center = center,
                    inner = inner,
                    level = level,
                    phase = phase,
                    waveHeight = 9.dp.toPx(),
                    topColor = Color(0xFF00E5FF).copy(alpha = 0.90f),
                    bottomColor = Color(0xFF1565C0),
                    phaseOffset = 0f
                )
                drawBubbles(center, inner, level, phase)
            }
        }

        // Progress arc
        if (clamped > 0f) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color(0xFF00E5FF), Color(0xFF64FFDA), Color(0xFF448AFF), Color(0xFF00E5FF)),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        // Glass highlight
        drawArc(
            color = Color.White.copy(alpha = 0.20f),
            startAngle = -150f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = Offset(center.x - inner + 8.dp.toPx(), center.y - inner + 8.dp.toPx()),
            size = Size(inner * 2f - 16.dp.toPx(), inner * 2f - 16.dp.toPx()),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawWave(
    center: Offset,
    inner: Float,
    level: Float,
    phase: Float,
    waveHeight: Float,
    topColor: Color,
    bottomColor: Color,
    phaseOffset: Float
) {
    val left = center.x - inner
    val right = center.x + inner
    val bottom = center.y + inner
    val waveLength = inner * 2f
    val step = 2.dp.toPx()
    val path = Path()
    path.moveTo(left, bottom)
    var x = left
    while (x <= right) {
        val angle = ((x - left) / waveLength) * 2f * PI.toFloat() +
            (phase + phaseOffset) * 2f * PI.toFloat()
        path.lineTo(x, level + sin(angle) * waveHeight)
        x += step
    }
    path.lineTo(right, bottom)
    path.close()
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(topColor, bottomColor),
            startY = level - waveHeight,
            endY = bottom
        )
    )
}

private fun DrawScope.drawBubbles(center: Offset, inner: Float, level: Float, phase: Float) {
    val bottom = center.y + inner
    for (i in 0 until 7) {
        val seed = ((i * 37 + 13) % 100) / 100f
        val bx = center.x - inner * 0.55f + seed * inner * 1.1f
        val rise = (phase + seed) % 1f
        val by = bottom - rise * (bottom - level)
        if (by > level + 4.dp.toPx()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = (2.5f + seed * 3f).dp.toPx(),
                center = Offset(bx, by)
            )
        }
    }
}

@Composable
fun BubbleBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "bubbles")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 12000, easing = LinearEasing)),
        label = "bubblePhase"
    )
    Canvas(modifier = modifier) {
        for (i in 0 until 16) {
            val seed = ((i * 53 + 7) % 97) / 97f
            val x = size.width * seed
            val p = (t + seed) % 1f
            val y = size.height * (1f - p)
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = (8f + seed * 22f).dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
