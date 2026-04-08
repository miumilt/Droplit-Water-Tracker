package com.example.droplit.feature.tracker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

internal val TrackerBackgroundTop = Color(0xFFE7FFF6)
internal val TrackerBackgroundBottom = Color(0xFFEAF7FF)
internal val TrackerInk = Color(0xFF182033)
internal val TrackerMuted = Color(0xFF6C7687)
internal val TrackerMutedSoft = Color(0xFF9AA4B5)
internal val TrackerLine = Color(0xFFE7EDF4)
internal val TrackerBlue = Color(0xFF8FD8FF)
internal val TrackerBlueDeep = Color(0xFF56B8F5)
internal val TrackerMint = Color(0xFF9DEFD7)
internal val TrackerTeal = Color(0xFF6CE2DA)
internal val TrackerSand = Color(0xFFFFCC85)
internal val TrackerCoral = Color(0xFFF9A1A1)
internal val TrackerLilac = Color(0xFFD9C7FF)
internal val TrackerSuccess = Color(0xFF66C58D)

@Composable
internal fun TrackerBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(TrackerBackgroundTop, Color(0xFFF6FFFC), TrackerBackgroundBottom),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(TrackerBlue.copy(alpha = 0.32f), Color.Transparent),
                        center = Offset(260f, 210f),
                        radius = 860f,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(TrackerMint.copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(980f, 1220f),
                        radius = 940f,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(TrackerTeal.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(860f, 180f),
                        radius = 760f,
                    ),
                ),
        )
        AmbientBubbles()
        content()
    }
}

@Composable
private fun AmbientBubbles() {
    val transition = rememberInfiniteTransition(label = "ambientBubbles")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(18_000, easing = LinearEasing)),
        label = "bubbleProgress",
    )
    val specs = remember {
        listOf(
            BubbleSpec(0.12f, 0.14f, 0.030f, TrackerBlue.copy(alpha = 0.16f)),
            BubbleSpec(0.28f, 0.42f, 0.020f, TrackerMint.copy(alpha = 0.14f)),
            BubbleSpec(0.56f, 0.68f, 0.026f, TrackerSand.copy(alpha = 0.16f)),
            BubbleSpec(0.76f, 0.28f, 0.018f, TrackerLilac.copy(alpha = 0.14f)),
            BubbleSpec(0.86f, 0.84f, 0.024f, TrackerBlue.copy(alpha = 0.12f)),
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        specs.forEach { spec ->
            val local = (progress + spec.offset) % 1f
            val x = size.width * spec.startX + sin(local * PI.toFloat() * 2f) * size.width * 0.035f
            val y = size.height * (1.08f - local * 1.16f)
            drawCircle(
                color = spec.color,
                radius = size.minDimension * spec.radius,
                center = Offset(x, y),
            )
        }
    }
}

@Composable
internal fun TrackerGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(30.dp),
    accentBrush: Brush? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.shadow(20.dp, shape, ambientColor = TrackerBlue.copy(alpha = 0.08f), spotColor = TrackerBlue.copy(alpha = 0.10f)),
        shape = shape,
        color = Color.White.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.86f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.74f), Color.White.copy(alpha = 0.36f)),
                    ),
                ),
        ) {
            if (accentBrush != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(accentBrush),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content,
            )
        }
    }
}

@Composable
internal fun TrackerPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector? = null,
    containerColor: Color = TrackerInk,
    contentColor: Color = Color.White,
) {
    val handleClick = rememberTrackerTap(onClick = onClick)
    Button(
        onClick = handleClick,
        modifier = modifier
            .height(58.dp)
            .shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = containerColor.copy(alpha = 0.22f), spotColor = containerColor.copy(alpha = 0.24f))
            .clip(RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(trailingIcon, contentDescription = null)
            }
        }
    }
}

@Composable
internal fun rememberTrackerTap(
    feedbackType: HapticFeedbackType = HapticFeedbackType.TextHandleMove,
    onClick: () -> Unit,
): () -> Unit {
    val haptics = LocalHapticFeedback.current
    val latestOnClick by rememberUpdatedState(onClick)

    return remember(haptics, feedbackType) {
        {
            haptics.performHapticFeedback(feedbackType)
            latestOnClick()
        }
    }
}

@Composable
internal fun TrackerReveal(
    delayMillis: Int = 0,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(durationMillis = 500, delayMillis = 40)) + slideInVertically(
            animationSpec = tween(durationMillis = 500, delayMillis = 40),
            initialOffsetY = { it / 6 },
        ),
    ) {
        content()
    }
}

@Composable
internal fun trackerFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TrackerInk,
    unfocusedTextColor = TrackerInk,
    disabledTextColor = TrackerMuted,
    focusedBorderColor = TrackerBlueDeep.copy(alpha = 0.75f),
    unfocusedBorderColor = Color.White.copy(alpha = 0.9f),
    disabledBorderColor = TrackerLine,
    focusedContainerColor = Color.White.copy(alpha = 0.76f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.52f),
    disabledContainerColor = Color.White.copy(alpha = 0.34f),
    cursorColor = TrackerBlueDeep,
    focusedLabelColor = TrackerBlueDeep,
    unfocusedLabelColor = TrackerMuted,
    focusedPlaceholderColor = TrackerMutedSoft,
    unfocusedPlaceholderColor = TrackerMutedSoft,
    focusedSupportingTextColor = TrackerMuted,
    unfocusedSupportingTextColor = TrackerMuted,
)

internal fun trackerColorFromHex(hex: String): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(TrackerBlueDeep)
}

private data class BubbleSpec(
    val startX: Float,
    val offset: Float,
    val radius: Float,
    val color: Color,
)
