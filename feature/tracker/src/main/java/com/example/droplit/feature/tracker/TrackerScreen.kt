package com.example.droplit.feature.tracker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.droplit.core.designsystem.component.DroplitBackground
import com.example.droplit.core.designsystem.component.GlassCard
import com.example.droplit.core.designsystem.theme.Mint300
import com.example.droplit.core.designsystem.theme.Ocean300
import com.example.droplit.core.designsystem.theme.Ocean500
import com.example.droplit.core.model.HydrationDaySummary
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.delay

private val quickAddOptions = listOf(150, 250, 350, 500)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TrackerScreen(
    state: TrackerUiState,
    celebrationNonce: Int,
    snackbarHostState: SnackbarHostState,
    onAddPreset: (Int) -> Unit,
    onEditGoal: () -> Unit,
    onShowCustomAmount: () -> Unit,
    onResetDay: () -> Unit,
) {
    val darkTheme = MaterialTheme.colorScheme.background.luminance() < 0.4f

    DroplitBackground(darkTheme = darkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.tracker_title),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                Text(
                                    text = state.currentDate.format(
                                        DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()),
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        navigationIcon = {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                modifier = Modifier.padding(start = 16.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        actions = {
                            IconButton(onClick = onEditGoal) {
                                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit_goal))
                            }
                            IconButton(onClick = onResetDay) {
                                Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.reset_day))
                            }
                        },
                    )
                },
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item { HeroCard(state = state, onEditGoal = onEditGoal) }
                    item {
                        QuickAddSection(
                            onAddPreset = onAddPreset,
                            onShowCustomAmount = onShowCustomAmount,
                        )
                    }
                    item { InsightsSection(state = state) }
                    item { WeeklyHistorySection(history = state.weeklyHistory, goalMl = state.dailyGoalMl) }
                }
            }

            CelebrationOverlay(
                trigger = celebrationNonce,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
private fun HeroCard(
    state: TrackerUiState,
    onEditGoal: () -> Unit,
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.tracker_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AnimatedContent(targetState = state.todayAmountMl, label = "todayAmount") { value ->
                        Text(
                            text = "$value ml",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (state.goalReachedToday) {
                            Mint300.copy(alpha = 0.28f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f)
                        },
                    ) {
                        Text(
                            text = if (state.goalReachedToday) {
                                "Goal complete"
                            } else {
                                "${state.remainingAmountMl} ml to go"
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                ProgressRing(progress = state.progressClamped, label = "${state.progressPercent}%")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryPill(
                    title = "Daily goal",
                    value = "${state.dailyGoalMl} ml",
                    modifier = Modifier.weight(1f),
                )
                SummaryPill(
                    title = "Remaining",
                    value = "${state.remainingAmountMl} ml",
                    modifier = Modifier.weight(1f),
                )
            }

            FilledTonalButton(
                onClick = onEditGoal,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.adjust_goal))
            }
        }
    }
}

@Composable
private fun ProgressRing(
    progress: Float,
    label: String,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "progressRing",
    )
    val shimmerTransition = rememberInfiniteTransition(label = "ringShimmer")
    val shimmerOffset by shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringGlow",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)

    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(120.dp)) {
            val stroke = 14.dp.toPx()
            val diameter = size.minDimension - stroke
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)

            drawArc(
                color = trackColor,
                startAngle = -210f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Ocean300, Mint300, Ocean500, Ocean300),
                    center = center.copy(y = center.y - shimmerOffset * 6f),
                ),
                startAngle = -210f,
                sweepAngle = 240f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = "today",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuickAddSection(
    onAddPreset: (Int) -> Unit,
    onShowCustomAmount: () -> Unit,
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "Quick add", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                quickAddOptions.take(2).forEach { amount ->
                    QuickAddButton(amount, { onAddPreset(amount) }, Modifier.weight(1f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                quickAddOptions.drop(2).forEach { amount ->
                    QuickAddButton(amount, { onAddPreset(amount) }, Modifier.weight(1f))
                }
            }
            Button(onClick = onShowCustomAmount, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.custom_amount))
            }
        }
    }
}

@Composable
private fun InsightsSection(
    state: TrackerUiState,
) {
    val bestDayLabel = state.bestDay?.date?.dayOfWeek
        ?.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        ?: "No data"

    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "Insights", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryPill(
                    title = "Average",
                    value = "${state.weeklyAverageMl} ml",
                    modifier = Modifier.weight(1f),
                )
                SummaryPill(
                    title = "Best day",
                    value = bestDayLabel,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun WeeklyHistorySection(
    history: List<HydrationDaySummary>,
    goalMl: Int,
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "Last 7 days", style = MaterialTheme.typography.titleLarge)

            if (history.isEmpty() || history.all { it.totalAmountMl == 0 }) {
                Text(
                    text = stringResource(R.string.history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    history.forEach { day ->
                        HistoryBar(
                            day = day,
                            goalMl = goalMl,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.SummaryPill(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun RowScope.QuickAddButton(
    amount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.sizeIn(minHeight = 72.dp),
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "+$amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(text = "ml", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun RowScope.HistoryBar(
    day: HydrationDaySummary,
    goalMl: Int,
    modifier: Modifier = Modifier,
) {
    val maxValue = remember(day.totalAmountMl, goalMl) { maxOf(goalMl, day.totalAmountMl, 1) }
    val targetHeight = (124.dp * (day.totalAmountMl.toFloat() / maxValue.toFloat())).coerceAtLeast(8.dp)
    val animatedHeight by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 280f),
        label = "historyBar",
    )
    val label = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(132.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
            )
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(animatedHeight)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(colors = listOf(Mint300, Ocean500))),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CelebrationOverlay(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    if (trigger == 0) return

    val particles = remember(trigger) {
        List(20) {
            ParticleSpec(
                startX = Random.nextFloat(),
                size = Random.nextFloat() * 10f + 8f,
                drift = Random.nextFloat() * 0.28f - 0.14f,
                delay = Random.nextFloat() * 0.12f,
            )
        }
    }
    var visible by remember(trigger) { mutableStateOf(true) }

    LaunchedEffect(trigger) {
        visible = true
        delay(1_500)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        val progress by animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = tween(durationMillis = 1_250),
            label = "celebrationProgress",
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { particle ->
                val localProgress = (progress - particle.delay).coerceIn(0f, 1f)
                val center = Offset(
                    x = size.width * (particle.startX + particle.drift * localProgress),
                    y = size.height * (0.72f - localProgress * 0.38f),
                )
                drawCircle(
                    color = if (particle.startX > 0.5f) Mint300 else Ocean300,
                    radius = particle.size,
                    center = center,
                    alpha = 1f - localProgress,
                )
            }
        }
    }
}

private data class ParticleSpec(
    val startX: Float,
    val size: Float,
    val drift: Float,
    val delay: Float,
)
