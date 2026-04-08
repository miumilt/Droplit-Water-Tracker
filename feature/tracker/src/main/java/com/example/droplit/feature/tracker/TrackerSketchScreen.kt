package com.example.droplit.feature.tracker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.droplit.core.model.DrinkIntakeSummary
import com.example.droplit.core.model.HydrationDaySummary
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

private enum class SketchTab { Home, Activity, Goal }

private val RussianLocale: Locale = Locale.forLanguageTag("ru")

private val quickAddOptions = listOf(
    150 to "глоток",
    250 to "стакан",
    350 to "после еды",
    500 to "бутылка",
)

@Composable
internal fun TrackerSketchScreen(
    state: TrackerUiState,
    celebrationNonce: Int,
    snackbarHostState: SnackbarHostState,
    onAddPreset: (Int) -> Unit,
    onEditGoal: () -> Unit,
    onShowCustomAmount: () -> Unit,
    onResetDay: () -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(SketchTab.Home) }

    TrackerBackdrop {
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
            ) {
                TrackerHeader(state = state)
                Spacer(Modifier.height(14.dp))

                AnimatedContent(
                    targetState = tab,
                    modifier = Modifier.weight(1f),
                    label = "trackerTab",
                ) { currentTab ->
                    when (currentTab) {
                        SketchTab.Home -> HomePage(
                            state = state,
                            onAddPreset = onAddPreset,
                            onShowCustomAmount = onShowCustomAmount,
                        )
                        SketchTab.Activity -> StatisticsPage(state = state)
                        SketchTab.Goal -> GoalPage(
                            state = state,
                            onEditGoal = onEditGoal,
                            onShowCustomAmount = onShowCustomAmount,
                            onResetDay = onResetDay,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                BottomNav(tab = tab, onSelect = { tab = it })
            }

            CenterActionButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 54.dp),
                onClick = onShowCustomAmount,
            )

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 132.dp),
            )

            TinyCelebrate(trigger = celebrationNonce, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun TrackerHeader(state: TrackerUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Hydration studio",
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = FontFamily.Serif,
                color = TrackerInk,
            )
            Text(
                text = state.currentDate.format(DateTimeFormatter.ofPattern("d MMMM, EEEE", RussianLocale)),
                style = MaterialTheme.typography.bodyMedium,
                color = TrackerMuted,
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.64f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = TrackerBlueDeep, modifier = Modifier.size(18.dp))
                Text(
                    text = "${state.progressPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = TrackerInk,
                )
            }
        }
    }
}

@Composable
private fun HomePage(
    state: TrackerUiState,
    onAddPreset: (Int) -> Unit,
    onShowCustomAmount: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TrackerReveal {
            HomeHeroCard(state)
        }

        TrackerReveal(delayMillis = 70) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CompactMetricCard(
                    title = "Осталось",
                    value = "${state.remainingAmountMl} мл",
                    accent = TrackerBlue,
                    modifier = Modifier.weight(1f),
                )
                CompactMetricCard(
                    title = "Следующий шаг",
                    value = "${nextRecommendedDose(state)} мл",
                    accent = TrackerMint,
                    modifier = Modifier.weight(1f),
                )
                CompactMetricCard(
                    title = "Средний день",
                    value = "${state.weeklyAverageMl} мл",
                    accent = TrackerSand,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        TrackerReveal(delayMillis = 120) {
            QuickAddCard(
                onAddPreset = onAddPreset,
                onShowCustomAmount = onShowCustomAmount,
            )
        }
        TrackerReveal(delayMillis = 170) {
            CoachCard(state)
        }
        TrackerReveal(delayMillis = 220) {
            DrinkBreakdownCard(state.drinkBreakdown)
        }
    }
}

@Composable
private fun HomeHeroCard(state: TrackerUiState) {
    TrackerGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentBrush = Brush.linearGradient(
            colors = listOf(TrackerBlue.copy(alpha = 0.13f), TrackerMint.copy(alpha = 0.16f), Color.Transparent),
            start = Offset.Zero,
            end = Offset(900f, 900f),
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = TrackerInk.copy(alpha = 0.06f)) {
                    Text(
                        text = if (state.goalReachedToday) "Цель закрыта" else "Сегодняшний баланс",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = TrackerInk,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Text(
                    text = "${state.todayAmountMl} / ${state.dailyGoalMl} мл",
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = FontFamily.Serif,
                    color = TrackerInk,
                )
                Text(
                    text = hydrationInsight(state),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TrackerMuted,
                )
            }

            LiquidOrb(
                progress = state.progressClamped,
                modifier = Modifier.size(170.dp),
            )
        }

        Spacer(Modifier.height(16.dp))
        LinearProgressTrack(progress = state.progressClamped)
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HeroStatChip(
                title = "Ритм",
                value = hydrationRhythmLabel(state),
                accent = TrackerMint,
                modifier = Modifier.weight(1f),
            )
            HeroStatChip(
                title = "Лучший напиток",
                value = state.topDrink?.drink?.label ?: "вода",
                accent = TrackerBlue,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LinearProgressTrack(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.72f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                .height(10.dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(TrackerTeal, TrackerBlueDeep, TrackerBlue),
                    ),
                ),
        )
    }
}

@Composable
private fun LiquidOrb(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val phaseTransition = rememberInfiniteTransition(label = "wavePhase")
    val phase by phaseTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(2_800, easing = LinearEasing)),
        label = "phase",
    )
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
        label = "liquidProgress",
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val circlePath = Path().apply {
                addOval(Rect(0f, 0f, size.width, size.height))
            }

            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.38f)),
                ),
                radius = size.minDimension / 2f,
            )

            clipPath(circlePath) {
                drawRect(color = TrackerBlue.copy(alpha = 0.08f))

                val waveTop = size.height * (0.82f - 0.58f * animatedProgress)
                val primaryWave = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, waveTop)
                    var x = 0f
                    while (x <= size.width) {
                        val y = waveTop + sin((x / size.width) * 2f * PI.toFloat() + phase) * 12f
                        lineTo(x, y)
                        x += 8f
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                val secondaryWave = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, waveTop + 8f)
                    var x = 0f
                    while (x <= size.width) {
                        val y = waveTop + 8f + sin((x / size.width) * 2f * PI.toFloat() + phase + 1.4f) * 10f
                        lineTo(x, y)
                        x += 8f
                    }
                    lineTo(size.width, size.height)
                    close()
                }

                drawPath(
                    path = secondaryWave,
                    brush = Brush.verticalGradient(
                        colors = listOf(TrackerBlue.copy(alpha = 0.58f), TrackerMint.copy(alpha = 0.46f)),
                    ),
                )
                drawPath(
                    path = primaryWave,
                    brush = Brush.verticalGradient(
                        colors = listOf(TrackerBlueDeep, TrackerBlue, TrackerMint),
                    ),
                )

                repeat(4) { index ->
                    val x = size.width * (0.24f + index * 0.16f)
                    val y = waveTop + 28f + sin(phase + index) * 14f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.38f),
                        radius = 5f + index,
                        center = Offset(x, y),
                    )
                }
            }

            drawCircle(
                color = Color.White.copy(alpha = 0.82f),
                radius = size.minDimension / 2f,
                style = Stroke(width = 6.dp.toPx()),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(animatedProgress * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Serif,
                color = TrackerInk,
            )
            Text(
                text = "today",
                style = MaterialTheme.typography.bodySmall,
                color = TrackerMuted,
            )
        }
    }
}

@Composable
private fun CompactMetricCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    TrackerGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Text(title, color = TrackerMuted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(4.dp))
        Text(value, color = TrackerInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(accent),
        )
    }
}

@Composable
private fun HeroStatChip(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.54f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, color = TrackerMuted, style = MaterialTheme.typography.bodySmall)
            Text(value, color = TrackerInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
    }
}

@Composable
private fun QuickAddCard(
    onAddPreset: (Int) -> Unit,
    onShowCustomAmount: () -> Unit,
) {
    TrackerGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentBrush = Brush.linearGradient(
            colors = listOf(Color.Transparent, TrackerBlue.copy(alpha = 0.09f)),
            start = Offset.Zero,
            end = Offset(1000f, 0f),
        ),
    ) {
        Text(
            text = "Быстро записать",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Serif,
            color = TrackerInk,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Самые частые действия вынесены на один экран без лишних шагов.",
            style = MaterialTheme.typography.bodyMedium,
            color = TrackerMuted,
        )
        Spacer(Modifier.height(14.dp))
        quickAddOptions.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { (amount, label) ->
                    QuickDoseButton(
                        amount = amount,
                        label = label,
                        modifier = Modifier.weight(1f),
                    ) {
                        onAddPreset(amount)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        TrackerPrimaryButton(
            label = "Свой напиток и объём",
            onClick = onShowCustomAmount,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = Icons.Default.Add,
        )
    }
}

@Composable
private fun RowScope.QuickDoseButton(
    amount: Int,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val handleClick = rememberTrackerTap(onClick = onClick)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = handleClick),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.60f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(text = "+$amount", color = TrackerInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(text = label, color = TrackerMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CoachCard(state: TrackerUiState) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = TrackerBlueDeep,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
        ) {
            Canvas(Modifier.matchParentSize()) {
                repeat(4) { index ->
                    val baseY = size.height * (0.44f + index * 0.12f)
                    val path = Path().apply {
                        moveTo(0f, baseY)
                        var x = 0f
                        while (x <= size.width) {
                            val y = baseY + sin((x / size.width) * 2f * PI.toFloat() + index) * (8f + index * 1.6f)
                            lineTo(x, y)
                            x += 8f
                        }
                    }
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = 0.22f),
                        style = Stroke(width = 2.4f, cap = StrokeCap.Round),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Мягкая подсказка на сейчас",
                    color = Color.White.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Serif,
                )
                Text(
                    text = hydrationInsight(state),
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = "Следующая запись: ${nextRecommendedDose(state)} мл",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun DrinkBreakdownCard(drinks: List<DrinkIntakeSummary>) {
    val topDrinks = remember(drinks) { drinks.sortedByDescending { it.amountMl }.take(3) }

    TrackerGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Напитки за сегодня",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Serif,
            color = TrackerInk,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (topDrinks.isEmpty()) "Добавь первый напиток, и здесь появится аккуратная разбивка по объёму." else "Видно не только сколько, но и из чего набирается дневной баланс.",
            style = MaterialTheme.typography.bodyMedium,
            color = TrackerMuted,
        )
        Spacer(Modifier.height(14.dp))

        if (topDrinks.isEmpty()) {
            SoftEmptyState(
                icon = Icons.Default.LocalDrink,
                title = "Пока только чистый лист",
                subtitle = "Запиши воду, чай или любой свой напиток",
                accent = TrackerBlue,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                topDrinks.forEach { item ->
                    val total = topDrinks.sumOf { it.amountMl }.coerceAtLeast(1)
                    DrinkMiniCard(
                        item = item,
                        ratio = item.amountMl / total.toFloat(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DrinkMiniCard(
    item: DrinkIntakeSummary,
    ratio: Float,
    modifier: Modifier = Modifier,
) {
    val accent = trackerColorFromHex(item.drink.colorHex)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = accent.copy(alpha = 0.16f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = item.drink.emoji, style = MaterialTheme.typography.titleLarge)
            Text(text = item.drink.label, color = TrackerInk, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Text(text = "${item.amountMl} мл", color = TrackerMuted, style = MaterialTheme.typography.bodySmall)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.22f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio.coerceIn(0.14f, 1f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
            }
        }
    }
}

@Composable
private fun SoftEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.58f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.16f),
                ) {}
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.82f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                    }
                }
            }
            Text(title, color = TrackerInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = subtitle,
                color = TrackerMuted,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StatisticsPage(state: TrackerUiState) {
    val bestDay = state.bestDay?.date?.dayOfWeek?.getDisplayName(TextStyle.SHORT, RussianLocale) ?: "-"
    val streak = goalStreak(state.weeklyHistory, state.dailyGoalMl)
    val initialSelection = remember(state.weeklyHistory) {
        state.weeklyHistory.maxByOrNull { it.totalAmountMl } ?: state.weeklyHistory.lastOrNull()
    }
    var selectedDay by remember(state.weeklyHistory) { mutableStateOf(initialSelection) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TrackerReveal {
            StatsOverviewCard(state = state, streak = streak, bestDay = bestDay)
        }
        TrackerReveal(delayMillis = 80) {
            FaceBarChartCard(
                history = state.weeklyHistory,
                goal = state.dailyGoalMl,
                selectedDay = selectedDay,
                onSelectDay = { selectedDay = it },
            )
        }
        TrackerReveal(delayMillis = 150) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HighlightStatCard(
                    title = "Лучший день",
                    value = bestDay,
                    subtitle = "по объёму за неделю",
                    accent = TrackerSand,
                    modifier = Modifier.weight(1f),
                )
                HighlightStatCard(
                    title = "Топ напиток",
                    value = state.topDrink?.drink?.label ?: "ещё нет",
                    subtitle = "лидер сегодня",
                    accent = TrackerMint,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        TrackerReveal(delayMillis = 210) {
            CoachCard(state)
        }
    }
}
@Composable
private fun StatsOverviewCard(
    state: TrackerUiState,
    streak: Int,
    bestDay: String,
) {
    TrackerGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentBrush = Brush.linearGradient(
            colors = listOf(TrackerBlue.copy(alpha = 0.12f), TrackerSand.copy(alpha = 0.10f)),
            start = Offset.Zero,
            end = Offset(1000f, 300f),
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Статистика", color = TrackerMuted, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "${state.weeklyAverageMl} мл",
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = FontFamily.Serif,
                    color = TrackerInk,
                )
                Text(
                    text = "средний объём за последние 7 дней",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrackerMuted,
                )
            }
            MiniRing(progress = (state.weeklyAverageMl.toFloat() / state.dailyGoalMl.toFloat()).coerceIn(0f, 1f))
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HeroStatChip("Серия", "$streak дн.", TrackerMint, Modifier.weight(1f))
            HeroStatChip("Лучший день", bestDay, TrackerSand, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniRing(progress: Float) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
        label = "miniRing",
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(92.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            drawArc(
                color = Color.White.copy(alpha = 0.72f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(TrackerMint, TrackerBlueDeep, TrackerSand, TrackerMint)),
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${(animated * 100).roundToInt()}%",
            color = TrackerInk,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun FaceBarChartCard(
    history: List<HydrationDaySummary>,
    goal: Int,
    selectedDay: HydrationDaySummary?,
    onSelectDay: (HydrationDaySummary) -> Unit,
) {
    TrackerGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Активность по дням",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Serif,
            color = TrackerInk,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Мягкий график показывает, где неделя была стабильной, а где хочется чуть больше воды.",
            style = MaterialTheme.typography.bodyMedium,
            color = TrackerMuted,
        )
        Spacer(Modifier.height(16.dp))

        if (history.isEmpty() || history.all { it.totalAmountMl == 0 }) {
            SoftEmptyState(
                icon = Icons.Default.BarChart,
                title = "График оживёт позже",
                subtitle = "Добавь несколько записей, и здесь появится недельная динамика",
                accent = TrackerLilac,
            )
        } else {
            selectedDay?.let { day ->
                SelectedDayInsight(
                    item = day,
                    goal = goal,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(14.dp))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                history.forEachIndexed { index, item ->
                    WeeklyFaceBar(
                        item = item,
                        goal = goal,
                        accent = accentForIndex(index),
                        selected = selectedDay?.date == item.date,
                        modifier = Modifier.weight(1f),
                        onSelect = { onSelectDay(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.WeeklyFaceBar(
    item: HydrationDaySummary,
    goal: Int,
    accent: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
) {
    val handleSelect = rememberTrackerTap(onClick = onSelect)
    val ratio = (item.totalAmountMl.toFloat() / goal.toFloat()).coerceIn(0f, 1.15f)
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
        label = "barRatio",
    )
    val barWidth by animateDpAsState(
        targetValue = if (selected) 30.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 320f),
        label = "barWidth",
    )

    Column(
        modifier = modifier.clickable(onClick = handleSelect),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        Text(
            text = progressFace(ratio),
            style = if (selected) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .height(146.dp)
                .width(barWidth)
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.62f)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((126.dp * animatedRatio.coerceAtLeast(0.08f)))
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.48f), accent),
                        ),
                    ),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.date.dayOfWeek.getDisplayName(TextStyle.SHORT, RussianLocale),
            color = if (selected) TrackerInk else TrackerMuted,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
private fun SelectedDayInsight(
    item: HydrationDaySummary,
    goal: Int,
    modifier: Modifier = Modifier,
) {
    val progress = if (goal == 0) 0 else ((item.totalAmountMl.toFloat() / goal) * 100).roundToInt()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.60f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.date.dayOfWeek.getDisplayName(TextStyle.FULL, RussianLocale),
                    color = TrackerInk,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${item.totalAmountMl} мл за день",
                    color = TrackerMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (progress >= 100) TrackerMint.copy(alpha = 0.26f) else TrackerBlue.copy(alpha = 0.18f),
            ) {
                Text(
                    text = "$progress%",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = TrackerInk,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun HighlightStatCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    TrackerGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        accentBrush = Brush.linearGradient(
            colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
            start = Offset.Zero,
            end = Offset(600f, 400f),
        ),
    ) {
        Text(title, color = TrackerMuted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(6.dp))
        Text(value, color = TrackerInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = TrackerMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun GoalPage(
    state: TrackerUiState,
    onEditGoal: () -> Unit,
    onShowCustomAmount: () -> Unit,
    onResetDay: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TrackerReveal {
            GoalOverviewCard(state = state)
        }
        TrackerReveal(delayMillis = 90) {
            GoalActionsCard(
                onEditGoal = onEditGoal,
                onShowCustomAmount = onShowCustomAmount,
                onResetDay = onResetDay,
            )
        }
        TrackerReveal(delayMillis = 160) {
            GoalSummaryCard(state = state)
        }
    }
}

@Composable
private fun GoalOverviewCard(state: TrackerUiState) {
    TrackerGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentBrush = Brush.linearGradient(
            colors = listOf(TrackerMint.copy(alpha = 0.14f), TrackerBlue.copy(alpha = 0.12f)),
            start = Offset.Zero,
            end = Offset(1000f, 300f),
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Цель на день", color = TrackerMuted, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "${state.dailyGoalMl} мл",
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = FontFamily.Serif,
                    color = TrackerInk,
                )
                Text(
                    text = if (state.goalReachedToday) "Сегодня всё закрыто спокойно и без догонялок." else "Осталось ${state.remainingAmountMl} мл до спокойного финиша.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrackerMuted,
                )
            }
            MiniRing(progress = state.progressClamped)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HeroStatChip("Выпито", "${state.todayAmountMl} мл", TrackerBlue, Modifier.weight(1f))
            HeroStatChip("Следующий шаг", "${nextRecommendedDose(state)} мл", TrackerMint, Modifier.weight(1f))
        }
    }
}

@Composable
private fun GoalActionsCard(
    onEditGoal: () -> Unit,
    onShowCustomAmount: () -> Unit,
    onResetDay: () -> Unit,
) {
    TrackerGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Управление",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Serif,
            color = TrackerInk,
        )
        Spacer(Modifier.height(12.dp))
        ActionTile(
            icon = Icons.Default.Edit,
            title = "Изменить дневную цель",
            subtitle = "Подстроить приложение под новый режим дня",
            accent = TrackerBlue,
            onClick = onEditGoal,
        )
        Spacer(Modifier.height(10.dp))
        ActionTile(
            icon = Icons.Default.AutoAwesome,
            title = "Добавить свой напиток",
            subtitle = "Открыть выбор напитка и ввести объём вручную",
            accent = TrackerMint,
            onClick = onShowCustomAmount,
        )
        Spacer(Modifier.height(10.dp))
        ActionTile(
            icon = Icons.Default.RestartAlt,
            title = "Сбросить сегодняшний день",
            subtitle = "Очистить записи и начать день заново",
            accent = TrackerCoral,
            onClick = onResetDay,
        )
    }
}
@Composable
private fun ActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val handleClick = rememberTrackerTap(onClick = onClick)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = handleClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.58f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = RoundedCornerShape(18.dp), color = accent.copy(alpha = 0.18f)) {
                Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = TrackerInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = TrackerMuted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Default.TrackChanges, contentDescription = null, tint = TrackerMutedSoft, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun GoalSummaryCard(state: TrackerUiState) {
    TrackerGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentBrush = Brush.linearGradient(
            colors = listOf(TrackerSand.copy(alpha = 0.12f), Color.Transparent),
            start = Offset.Zero,
            end = Offset(900f, 600f),
        ),
    ) {
        Text(
            text = "Как держать темп",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Serif,
            color = TrackerInk,
        )
        Spacer(Modifier.height(12.dp))
        SummaryLine(label = "Средний день", value = "${state.weeklyAverageMl} мл")
        SummaryLine(label = "Лучший напиток", value = state.topDrink?.drink?.label ?: "пока нет")
        SummaryLine(label = "Серия по цели", value = "${goalStreak(state.weeklyHistory, state.dailyGoalMl)} дней")
        Spacer(Modifier.height(10.dp))
        Text(
            text = hydrationInsight(state),
            style = MaterialTheme.typography.bodyMedium,
            color = TrackerMuted,
        )
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = TrackerMuted, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = TrackerInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BottomNav(
    tab: SketchTab,
    onSelect: (SketchTab) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.White.copy(alpha = 0.90f),
        modifier = Modifier.navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem(
                title = "Сегодня",
                icon = Icons.Default.WaterDrop,
                selected = tab == SketchTab.Home,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(SketchTab.Home) },
            )
            NavItem(
                title = "Статистика",
                icon = Icons.Default.BarChart,
                selected = tab == SketchTab.Activity,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(SketchTab.Activity) },
            )
            Spacer(Modifier.width(66.dp))
            NavItem(
                title = "Цель",
                icon = Icons.Default.TrackChanges,
                selected = tab == SketchTab.Goal,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(SketchTab.Goal) },
            )
        }
    }
}

@Composable
private fun NavItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val handleClick = rememberTrackerTap(onClick = onClick)
    val tint = if (selected) TrackerBlueDeep else TrackerMutedSoft

    Column(
        modifier = modifier.clickable(onClick = handleClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            text = title,
            color = tint,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
private fun CenterActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val handleClick = rememberTrackerTap(onClick = onClick)

    Box(
        modifier = modifier
            .size(60.dp)
            .shadow(18.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.linearGradient(colors = listOf(TrackerBlueDeep, TrackerTeal)))
            .clickable(onClick = handleClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Add, contentDescription = "Добавить", tint = Color.White, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun TinyCelebrate(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    if (trigger == 0) return

    val particles = remember(trigger) {
        List(18) {
            Spark(
                startX = Random.nextFloat(),
                size = Random.nextFloat() * 7f + 5f,
                drift = Random.nextFloat() * 0.22f - 0.11f,
                delay = Random.nextFloat() * 0.16f,
            )
        }
    }
    var visible by remember(trigger) { mutableStateOf(true) }

    LaunchedEffect(trigger) {
        visible = true
        delay(1_200)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(260)),
        modifier = modifier,
    ) {
        val progress by animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = tween(1_050, easing = FastOutSlowInEasing),
            label = "celebrationProgress",
        )

        Canvas(Modifier.fillMaxSize()) {
            particles.forEachIndexed { index, particle ->
                val localProgress = (progress - particle.delay).coerceIn(0f, 1f)
                drawCircle(
                    color = when (index % 3) {
                        0 -> TrackerBlue
                        1 -> TrackerMint
                        else -> TrackerSand
                    },
                    radius = particle.size,
                    center = Offset(
                        x = size.width * (particle.startX + particle.drift * localProgress),
                        y = size.height * (0.72f - 0.34f * localProgress),
                    ),
                    alpha = 1f - localProgress,
                )
            }
        }
    }
}

private fun accentForIndex(index: Int): Color {
    return when (index % 4) {
        0 -> TrackerBlueDeep
        1 -> TrackerMint
        2 -> TrackerSand
        else -> TrackerLilac
    }
}

private fun progressFace(ratio: Float): String {
    return when {
        ratio >= 1f -> "😄"
        ratio >= 0.75f -> "🙂"
        ratio >= 0.45f -> "😌"
        else -> "🥱"
    }
}

private fun goalStreak(history: List<HydrationDaySummary>, goal: Int): Int {
    if (history.isEmpty()) return 0
    val ordered = history.sortedByDescending { it.date }
    var streak = 0
    ordered.forEach { day ->
        if (day.totalAmountMl >= goal) {
            streak += 1
        } else {
            return streak
        }
    }
    return streak
}

private fun nextRecommendedDose(state: TrackerUiState): Int {
    val remaining = state.remainingAmountMl
    if (remaining <= 0) return 150
    return (remaining / 4f).roundToInt().coerceIn(150, 450)
}

private fun hydrationRhythmLabel(state: TrackerUiState): String {
    return when {
        state.progressPercent >= 95 -> "идеальный"
        state.progressPercent >= 65 -> "ровный"
        state.progressPercent >= 35 -> "нормальный"
        else -> "мягкий старт"
    }
}

private fun hydrationInsight(state: TrackerUiState): String {
    return when {
        state.goalReachedToday -> "Цель уже выполнена. Можно просто поддерживать комфортный темп без спешки."
        state.remainingAmountMl >= 1_200 -> "Сейчас лучше разбить остаток на четыре спокойных подхода по 250-300 мл."
        state.remainingAmountMl >= 700 -> "Ещё пара стаканов в течение дня и баланс станет ощутимо ровнее."
        state.remainingAmountMl >= 300 -> "Финиш близко: хватит одного-двух небольших стаканов."
        state.remainingAmountMl > 0 -> "До цели совсем немного. Запиши небольшой объём и спокойно закрывай день."
        else -> "Баланс в порядке. Сохраняй этот ритм как базовый сценарий."
    }
}

private data class Spark(
    val startX: Float,
    val size: Float,
    val drift: Float,
    val delay: Float,
)
