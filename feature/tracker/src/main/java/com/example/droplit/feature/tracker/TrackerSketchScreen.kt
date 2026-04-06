
package com.example.droplit.feature.tracker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.droplit.core.model.DrinkCatalog
import com.example.droplit.core.model.DrinkIntakeSummary
import com.example.droplit.core.model.HydrationDaySummary
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

private enum class SketchTab { Activity, Vessel, Goal }

private val AccentBlue = Color(0xFF2E9EFF)
private val AccentBlueSoft = Color(0xFF63C8FF)
private val AccentCoral = Color(0xFFFF6E8E)
private val AccentGreen = Color(0xFF67C76F)
private val AccentPurple = Color(0xFFC37DFF)
private val BgTop = Color(0xFF0C4E8C)
private val BgMid = Color(0xFF121B2A)
private val BgBottom = Color(0xFF060A10)
private val CardMain = Color(0xFF0E1420)
private val CardSecondary = Color(0xFF141C2A)
private val CardMuted = Color(0xFF1A2435)
private val TextPrimary = Color(0xFFF7F9FF)
private val TextMuted = Color(0xFF95A2B8)
private val BottomShell = Color(0xFFF2F3F7)
private val BottomInk = Color(0xFF121419)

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
    var tab by rememberSaveable { mutableStateOf(SketchTab.Vessel) }

    ReferenceBackground {
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Header(state)
                Spacer(Modifier.height(12.dp))
                AnimatedContent(
                    targetState = tab,
                    modifier = Modifier.weight(1f),
                    label = "tabContent",
                ) { currentTab ->
                    when (currentTab) {
                        SketchTab.Vessel -> VesselPage(
                            state = state,
                            onAddPreset = onAddPreset,
                            onShowCustomAmount = onShowCustomAmount,
                        )
                        SketchTab.Activity -> ActivityPage(state)
                        SketchTab.Goal -> GoalPage(
                            state = state,
                            onEditGoal = onEditGoal,
                            onShowCustomAmount = onShowCustomAmount,
                            onResetDay = onResetDay,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                BottomNav(tab = tab, onSelect = { tab = it })
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 92.dp),
            )
            TinyCelebrate(trigger = celebrationNonce, modifier = Modifier.matchParentSize())
        }
    }
}

@Composable
private fun ReferenceBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BgTop, BgMid, BgBottom),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(AccentBlue.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(260f, 160f),
                        radius = 760f,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(AccentBlueSoft.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(920f, 1260f),
                        radius = 980f,
                    ),
                ),
        )
        content()
    }
}

@Composable
private fun Header(state: TrackerUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "Good hydration",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
            Text(
                text = state.currentDate.format(DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("ru"))),
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
            )
        }

        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.11f)) {
            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Профиль",
                    tint = TextPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}
@Composable
private fun VesselPage(
    state: TrackerUiState,
    onAddPreset: (Int) -> Unit,
    onShowCustomAmount: () -> Unit,
) {
    val remainingGlasses = if (state.remainingAmountMl == 0) 0 else ceil(state.remainingAmountMl / 250f).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TodayTargetCard(state)
        TodayDrinkBoard(state.drinkBreakdown)

        DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 24.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Сосуд",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Тут можно подключить твою собственную анимацию (Lottie / Rive).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
                VesselHeroSlot(
                    progress = state.progressClamped,
                    amountMl = state.todayAmountMl,
                    goalMl = state.dailyGoalMl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                )
            }
        }

        Button(
            onClick = onShowCustomAmount,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Добавить жидкость", fontWeight = FontWeight.SemiBold)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickDoseChip("+150", "глоток", AccentBlue, modifier = Modifier.weight(1f)) { onAddPreset(150) }
            QuickDoseChip("+250", "стакан", AccentCoral, modifier = Modifier.weight(1f)) { onAddPreset(250) }
            QuickDoseChip("+400", "бутылка", AccentBlue, modifier = Modifier.weight(1f)) { onAddPreset(400) }
        }

        DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 18.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("План на остаток дня", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (remainingGlasses == 0) "Цель закрыта, держим комфортный ритм" else "Осталось $remainingGlasses стак. по 250 мл",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                ActivityBadge(value = "${state.remainingAmountMl} мл")
            }
        }
    }
}

@Composable
private fun ActivityPage(state: TrackerUiState) {
    val successfulDays = state.weeklyHistory.count { it.totalAmountMl >= state.dailyGoalMl }
    val bestDay = state.bestDay?.date?.dayOfWeek?.getDisplayName(TextStyle.SHORT, Locale("ru")) ?: "-"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        WeekOverviewCard(state)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatPill("Среднее", "${state.weeklyAverageMl} мл", AccentBlue, Modifier.weight(1f))
            StatPill("Цель/неделя", "$successfulDays дн.", AccentGreen, Modifier.weight(1f))
            StatPill("Лучший", bestDay, AccentCoral, Modifier.weight(1f))
        }

        DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 22.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Activity Progress", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    ActivityBadge("${state.progressPercent}%")
                }
                ActivityBars(
                    history = state.weeklyHistory,
                    goal = state.dailyGoalMl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                )
            }
        }

        BlueWaveCard()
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 24.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Goal Focus", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (state.goalReachedToday) "Цель выполнена, можно просто поддерживать" else "До цели ещё ${state.remainingAmountMl} мл",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                GoalRing(percent = state.progressPercent)
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile("Дневная цель", "${state.dailyGoalMl} мл", AccentBlue, modifier = Modifier.weight(1f))
                MetricTile("Сейчас", "${state.todayAmountMl} мл", AccentCoral, modifier = Modifier.weight(1f))
            }
        }

        DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 20.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Goal Actions", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                Button(onClick = onEditGoal, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text("Изменить цель")
                }
                FilledTonalButton(onClick = onShowCustomAmount, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text("Добавить свой объём")
                }
                FilledTonalButton(onClick = onResetDay, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text("Сбросить день")
                }
            }
        }

        DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 18.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentPurple)
                    Column {
                        Text("Подсказка", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                        Text("Лучше закрывать цель в 4-6 подходов за день.", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
                ActivityBadge("${state.progressPercent}%")
            }
        }
    }
}

@Composable
private fun TodayTargetCard(state: TrackerUiState) {
    DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 24.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Today Target", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                Surface(shape = CircleShape, color = AccentBlue.copy(alpha = 0.22f)) {
                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Water intake", "${state.todayAmountMl} мл", AccentBlue, Modifier.weight(1f))
                MetricTile("Remaining", "${state.remainingAmountMl} мл", AccentCoral, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TodayDrinkBoard(drinks: List<DrinkIntakeSummary>) {
    val top = if (drinks.isEmpty()) {
        listOf(
            DrinkIntakeSummary(DrinkCatalog.water, 0),
            DrinkIntakeSummary(DrinkCatalog.presets[1], 0),
            DrinkIntakeSummary(DrinkCatalog.presets[2], 0),
            DrinkIntakeSummary(DrinkCatalog.presets[3], 0),
        )
    } else {
        drinks.sortedByDescending { it.amountMl }.take(4)
    }
    val total = top.sumOf { it.amountMl }.coerceAtLeast(1)

    DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 22.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Что пил сегодня", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                top.forEach { item ->
                    DrinkTodayTile(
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
private fun DrinkTodayTile(
    item: DrinkIntakeSummary,
    ratio: Float,
    modifier: Modifier = Modifier,
) {
    val accent = colorFromHex(item.drink.colorHex)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CardMuted,
    ) {
        Column {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(item.drink.emoji)
                Text(item.drink.label, color = TextMuted, style = MaterialTheme.typography.labelSmall)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp * ratio.coerceIn(0.12f, 1f))
                        .background(accent),
                )
                Text(
                    text = if (item.amountMl == 0) "0" else item.amountMl.toString(),
                    modifier = Modifier.padding(bottom = 6.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun WeekOverviewCard(state: TrackerUiState) {
    DarkCard(modifier = Modifier.fillMaxWidth(), rounded = 24.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("This week", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                Text("${state.weeklyAverageMl} ml", color = TextPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(8.dp), color = AccentBlue.copy(alpha = 0.22f)) {
                    Text(
                        text = "Track activity",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        color = AccentBlueSoft,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            ProgressRingMini(percent = state.progressPercent)
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("5", "6", "7", "Today", "9", "10", "11").forEachIndexed { idx, value ->
                val highlighted = idx == 3
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (highlighted) Color(0xFF5E3148) else Color.Transparent,
                ) {
                    Text(
                        text = value,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = if (highlighted) Color.White else TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}
@Composable
private fun BlueWaveCard() {
    Surface(shape = RoundedCornerShape(20.dp), color = AccentBlue) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Last hydration rhythm", color = Color.White.copy(alpha = 0.94f), style = MaterialTheme.typography.titleSmall)
                Text("Стабильно, продолжайте в том же темпе", color = Color.White.copy(alpha = 0.74f), style = MaterialTheme.typography.bodySmall)
            }
            Canvas(Modifier.matchParentSize().padding(top = 36.dp, start = 6.dp, end = 6.dp)) {
                val waveColor = Color.White.copy(alpha = 0.62f)
                repeat(4) { index ->
                    val yShift = size.height * (0.18f + index * 0.18f)
                    val path = Path().apply {
                        moveTo(0f, yShift)
                        var x = 0f
                        while (x <= size.width) {
                            val y = yShift + sin((x / size.width) * 2f * PI.toFloat() + index) * (8f + index * 1.8f)
                            lineTo(x, y)
                            x += 8f
                        }
                    }
                    drawPath(path = path, color = waveColor, style = Stroke(width = 2.2f, cap = StrokeCap.Round))
                }
            }
        }
    }
}

@Composable
private fun GoalRing(percent: Int) {
    val animated by animateFloatAsState(
        targetValue = percent.coerceIn(0, 100) / 100f,
        animationSpec = spring(),
        label = "goalRing",
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(86.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            drawArc(
                color = Color.White.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(AccentBlue, AccentBlueSoft, AccentCoral, AccentBlue)),
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text("$percent%", color = TextPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProgressRingMini(percent: Int) {
    val animated by animateFloatAsState(
        targetValue = percent.coerceIn(0, 100) / 100f,
        animationSpec = spring(),
        label = "miniRing",
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(86.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            drawArc(
                color = Color.White.copy(alpha = 0.15f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(AccentBlue, AccentCoral, AccentBlue)),
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text("$percent%", color = TextPrimary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun VesselHeroSlot(
    progress: Float,
    amountMl: Int,
    goalMl: Int,
    modifier: Modifier = Modifier,
) {
    val phase = remember { Random.nextFloat() * (2f * PI).toFloat() }
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 220f),
        label = "vesselSlot",
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.34f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = Color.White.copy(alpha = 0.05f), radius = radius * 1.2f, center = center)
            drawCircle(color = CardSecondary, radius = radius, center = center)
            drawCircle(color = Color.White.copy(alpha = 0.18f), radius = radius, center = center, style = Stroke(width = 4.dp.toPx()))

            val bottom = center.y + radius * 0.76f
            val top = bottom - radius * 1.5f * animatedProgress
            val left = center.x - radius * 0.8f
            val right = center.x + radius * 0.8f
            val width = right - left
            val amp = 6.dp.toPx()
            val liquid = Path().apply {
                moveTo(left, bottom)
                lineTo(left, top)
                var x = 0f
                while (x <= width) {
                    lineTo(left + x, top + sin((x / width) * 2f * PI.toFloat() + phase) * amp)
                    x += 8.dp.toPx()
                }
                lineTo(right, bottom)
                close()
            }
            drawPath(liquid, brush = Brush.verticalGradient(listOf(AccentBlueSoft, AccentBlue), startY = top, endY = bottom))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            Text("$amountMl / $goalMl мл", color = TextPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text("Slot for custom animation", color = TextMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun DarkCard(
    modifier: Modifier = Modifier,
    rounded: androidx.compose.ui.unit.Dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(rounded),
        color = CardMain.copy(alpha = 0.96f),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            content = content,
        )
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = CardSecondary) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(title, color = TextMuted, style = MaterialTheme.typography.labelSmall)
            Text(value, color = TextPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .padding(top = 3.dp)
                    .width(30.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
    }
}

@Composable
private fun StatPill(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = CardSecondary) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(title, color = TextMuted, style = MaterialTheme.typography.labelSmall)
            Text(value, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
    }
}

@Composable
private fun ActivityBadge(value: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = AccentBlue.copy(alpha = 0.22f)) {
        Text(
            text = value,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = AccentBlueSoft,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun RowScope.QuickDoseChip(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = CardMain,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(value, color = TextPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(label, color = TextMuted, style = MaterialTheme.typography.bodySmall)
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .width(24.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
    }
}

@Composable
private fun ActivityBars(
    history: List<HydrationDaySummary>,
    goal: Int,
    modifier: Modifier = Modifier,
) {
    if (history.isEmpty() || history.all { it.totalAmountMl == 0 }) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("График появится после первых записей", color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
        return
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        history.forEachIndexed { index, item ->
            WeeklyBar(
                item = item,
                goal = goal,
                accent = if (index % 2 == 0) AccentBlue else AccentCoral,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun RowScope.WeeklyBar(
    item: HydrationDaySummary,
    goal: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val maxValue = remember(item.totalAmountMl, goal) { maxOf(goal, item.totalAmountMl, 1) }
    val barHeight by animateFloatAsState(
        targetValue = (112f * item.totalAmountMl / maxValue.toFloat()).coerceAtLeast(10f),
        animationSpec = spring(),
        label = "weeklyBar",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        Box(
            modifier = Modifier
                .height(130.dp)
                .width(18.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(accent),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(item.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("ru")), color = TextMuted, style = MaterialTheme.typography.labelSmall)
    }
}
@Composable
private fun BottomNav(
    tab: SketchTab,
    onSelect: (SketchTab) -> Unit,
) {
    Surface(shape = RoundedCornerShape(20.dp), color = BottomShell) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavTab(
                title = "Home",
                icon = Icons.Default.WaterDrop,
                selected = tab == SketchTab.Vessel,
                modifier = Modifier.weight(1f),
            ) { onSelect(SketchTab.Vessel) }

            NavTab(
                title = "Activity",
                icon = Icons.Default.BarChart,
                selected = tab == SketchTab.Activity,
                modifier = Modifier.weight(1f),
            ) { onSelect(SketchTab.Activity) }

            CenterActionTab(modifier = Modifier.padding(horizontal = 3.dp), onClick = { onSelect(SketchTab.Vessel) })

            NavTab(
                title = "Goals",
                icon = Icons.Default.TrackChanges,
                selected = tab == SketchTab.Goal,
                modifier = Modifier.weight(1f),
            ) { onSelect(SketchTab.Goal) }

            NavTab(
                title = "More",
                icon = Icons.Default.AccountCircle,
                selected = false,
                modifier = Modifier.weight(1f),
            ) {}
        }
    }
}

@Composable
private fun NavTab(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val tint = if (selected) AccentBlue else Color(0xFF7D8596)
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
        Text(title, color = tint, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
private fun CenterActionTab(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = CircleShape,
        color = BottomInk,
    ) {
        Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun TinyCelebrate(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    if (trigger == 0) return

    val particles = remember(trigger) {
        List(16) {
            Spark(
                startX = Random.nextFloat(),
                size = Random.nextFloat() * 7f + 6f,
                drift = Random.nextFloat() * 0.2f - 0.1f,
                delay = Random.nextFloat() * 0.14f,
            )
        }
    }
    var visible by remember(trigger) { mutableStateOf(true) }

    LaunchedEffect(trigger) {
        visible = true
        delay(1200)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(240)),
        modifier = modifier,
    ) {
        val progress by animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = tween(1000, easing = FastOutSlowInEasing),
            label = "celebration",
        )

        Canvas(Modifier.fillMaxSize()) {
            particles.forEach { particle ->
                val localProgress = (progress - particle.delay).coerceIn(0f, 1f)
                drawCircle(
                    color = if (particle.startX > 0.5f) AccentBlue else AccentCoral,
                    radius = particle.size,
                    center = Offset(
                        x = size.width * (particle.startX + particle.drift * localProgress),
                        y = size.height * (0.74f - 0.34f * localProgress),
                    ),
                    alpha = 1f - localProgress,
                )
            }
        }
    }
}

private fun colorFromHex(hex: String): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(AccentBlue)
}

private data class Spark(
    val startX: Float,
    val size: Float,
    val drift: Float,
    val delay: Float,
)
