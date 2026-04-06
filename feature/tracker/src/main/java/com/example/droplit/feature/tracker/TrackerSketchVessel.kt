package com.example.droplit.feature.tracker

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.droplit.core.designsystem.theme.Coral300
import com.example.droplit.core.designsystem.theme.Mint200
import com.example.droplit.core.designsystem.theme.Ocean300
import com.example.droplit.core.designsystem.theme.Ocean500
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun CartoonVessel(
    progress: Float,
    amountMl: Int,
    goalMl: Int,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 250f),
        label = "vesselProgress",
    )
    val infiniteTransition = rememberInfiniteTransition(label = "vesselWave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(2600, easing = LinearEasing)),
        label = "wavePhase",
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            val cx = size.width / 2f
            val top = size.height * 0.08f
            val neckBottom = size.height * 0.25f
            val neckWidth = size.width * 0.18f
            val shoulderY = size.height * 0.32f
            val bodyTop = size.height * 0.33f
            val bodyBottom = size.height * 0.9f
            val bodyWidth = size.width * 0.5f
            val glassTint = Mint200.copy(alpha = 0.22f)
            val outline = Color(0xFF2A3F5F)

            val vesselPath = Path().apply {
                moveTo(cx - neckWidth / 2f, top)
                lineTo(cx - neckWidth / 2f, neckBottom)
                quadraticTo(cx - bodyWidth * 0.44f, shoulderY, cx - bodyWidth * 0.48f, bodyTop + 8.dp.toPx())
                cubicTo(
                    cx - bodyWidth * 0.68f,
                    bodyTop + size.height * 0.12f,
                    cx - bodyWidth * 0.58f,
                    bodyBottom - size.height * 0.04f,
                    cx,
                    bodyBottom,
                )
                cubicTo(
                    cx + bodyWidth * 0.58f,
                    bodyBottom - size.height * 0.04f,
                    cx + bodyWidth * 0.68f,
                    bodyTop + size.height * 0.12f,
                    cx + bodyWidth * 0.48f,
                    bodyTop + 8.dp.toPx(),
                )
                quadraticTo(cx + bodyWidth * 0.44f, shoulderY, cx + neckWidth / 2f, neckBottom)
                lineTo(cx + neckWidth / 2f, top)
                close()
            }

            drawCircle(
                color = Coral300.copy(alpha = 0.10f),
                radius = bodyWidth * 0.85f,
                center = Offset(cx, bodyBottom - bodyWidth * 0.18f),
            )
            drawPath(
                path = vesselPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        glassTint,
                    ),
                ),
            )

            clipPath(vesselPath) {
                val liquidBottom = bodyBottom + 12.dp.toPx()
                val liquidTopMin = bodyTop + size.height * 0.12f
                val liquidTop = liquidBottom - (liquidBottom - liquidTopMin) * animatedProgress
                val left = cx - bodyWidth * 0.58f
                val right = cx + bodyWidth * 0.58f
                val waveWidth = right - left
                val amplitude = 9.dp.toPx()

                val liquidPath = Path().apply {
                    moveTo(left, liquidBottom)
                    lineTo(left, liquidTop)
                    var x = 0f
                    while (x <= waveWidth) {
                        lineTo(
                            left + x,
                            liquidTop + sin((x / waveWidth) * 2f * PI.toFloat() + phase) * amplitude,
                        )
                        x += 8.dp.toPx()
                    }
                    lineTo(right, liquidBottom)
                    close()
                }

                drawPath(
                    path = liquidPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Ocean300, Ocean500),
                        startY = liquidTop,
                        endY = liquidBottom,
                    ),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.26f),
                    radius = 10.dp.toPx(),
                    center = Offset(cx - bodyWidth * 0.12f, liquidTop + 40.dp.toPx()),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.18f),
                    radius = 6.dp.toPx(),
                    center = Offset(cx + bodyWidth * 0.1f, liquidTop + 68.dp.toPx()),
                )
            }

            drawPath(
                path = vesselPath,
                color = outline,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(cx - bodyWidth * 0.18f, bodyTop + 24.dp.toPx()),
                end = Offset(cx - bodyWidth * 0.08f, bodyBottom - 34.dp.toPx()),
                strokeWidth = 10.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(cx - neckWidth * 0.18f, top + 12.dp.toPx()),
                end = Offset(cx - neckWidth * 0.04f, neckBottom - 10.dp.toPx()),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        Text(
            text = "$amountMl / $goalMl мл",
            modifier = Modifier.padding(top = 160.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
