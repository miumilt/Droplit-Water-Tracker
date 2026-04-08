package com.example.droplit.feature.tracker

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.droplit.core.model.DrinkCatalog
import com.example.droplit.core.model.DrinkEntry
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TrackerRoute(
    viewModel: TrackerViewModel,
) {
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val showEntrySurvey by viewModel.showEntrySurvey.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    var showGoalDialog by rememberSaveable { mutableStateOf(false) }
    var showDrinkPickerDialog by rememberSaveable { mutableStateOf(false) }
    var showCustomDrinkDialog by rememberSaveable { mutableStateOf(false) }
    var showCustomAmountDialog by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var selectedDrinkKey by rememberSaveable { mutableStateOf(DrinkCatalog.water.key) }
    var selectedDrinkLabel by rememberSaveable { mutableStateOf(DrinkCatalog.water.label) }
    var selectedDrinkColor by rememberSaveable { mutableStateOf(DrinkCatalog.water.colorHex) }
    var selectedDrinkEmoji by rememberSaveable { mutableStateOf(DrinkCatalog.water.emoji) }
    var celebrationNonce by remember { mutableIntStateOf(0) }

    val selectedDrink = remember(
        selectedDrinkKey,
        selectedDrinkLabel,
        selectedDrinkColor,
        selectedDrinkEmoji,
    ) {
        DrinkEntry(
            key = selectedDrinkKey,
            label = selectedDrinkLabel,
            colorHex = selectedDrinkColor,
            emoji = selectedDrinkEmoji,
        )
    }
    val goalReachedMessage = stringResource(R.string.goal_reached_message)

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onResume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is TrackerUiEvent.Message -> snackbarHostState.showSnackbar(event.value)
                TrackerUiEvent.CelebrateGoal -> {
                    celebrationNonce += 1
                    snackbarHostState.showSnackbar(goalReachedMessage)
                }
            }
        }
    }

    if (!onboardingCompleted) {
        OnboardingScreen { goalMl ->
            viewModel.completeOnboarding(goalMl)
        }
        return
    }

    TrackerSketchScreen(
        state = uiState,
        celebrationNonce = celebrationNonce,
        snackbarHostState = snackbarHostState,
        onAddPreset = viewModel::addWater,
        onEditGoal = { showGoalDialog = true },
        onShowCustomAmount = { showDrinkPickerDialog = true },
        onResetDay = { showResetDialog = true },
    )

    if (showEntrySurvey) {
        EntrySurveyDialog(
            initialGoalMl = uiState.dailyGoalMl,
            onDismiss = viewModel::dismissEntrySurvey,
            onApplyGoal = { goalMl ->
                viewModel.updateDailyGoal(goalMl)
                viewModel.dismissEntrySurvey()
            },
        )
    }

    if (showGoalDialog) {
        NumberInputDialog(
            title = stringResource(R.string.goal_dialog_title),
            hint = stringResource(R.string.goal_dialog_hint),
            supportingText = stringResource(R.string.goal_dialog_supporting),
            initialValue = uiState.dailyGoalMl,
            confirmLabel = stringResource(R.string.goal_dialog_confirm),
            onDismiss = { showGoalDialog = false },
            onConfirm = { goal ->
                viewModel.updateDailyGoal(goal)
                showGoalDialog = false
            },
        )
    }

    if (showDrinkPickerDialog) {
        DrinkPickerDialog(
            selectedKey = selectedDrink.key,
            onDismiss = { showDrinkPickerDialog = false },
            onPickPreset = { drink ->
                selectedDrinkKey = drink.key
                selectedDrinkLabel = drink.label
                selectedDrinkColor = drink.colorHex
                selectedDrinkEmoji = drink.emoji
                showDrinkPickerDialog = false
                showCustomAmountDialog = true
            },
            onAddCustomDrink = {
                showDrinkPickerDialog = false
                showCustomDrinkDialog = true
            },
        )
    }

    if (showCustomDrinkDialog) {
        CustomDrinkDialog(
            onDismiss = { showCustomDrinkDialog = false },
            onConfirm = { drink ->
                selectedDrinkKey = drink.key
                selectedDrinkLabel = drink.label
                selectedDrinkColor = drink.colorHex
                selectedDrinkEmoji = drink.emoji
                showCustomDrinkDialog = false
                showCustomAmountDialog = true
            },
        )
    }

    if (showCustomAmountDialog) {
        NumberInputDialog(
            title = "${stringResource(R.string.custom_dialog_title)}: ${selectedDrink.label}",
            hint = stringResource(R.string.custom_dialog_hint),
            supportingText = stringResource(R.string.custom_dialog_supporting),
            initialValue = 300,
            confirmLabel = stringResource(R.string.custom_dialog_confirm),
            onDismiss = { showCustomAmountDialog = false },
            onConfirm = { amount ->
                viewModel.addWater(amount, selectedDrink)
                showCustomAmountDialog = false
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.reset_dialog_title)) },
            text = { Text(stringResource(R.string.reset_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetToday()
                        showResetDialog = false
                    },
                ) {
                    Text(stringResource(R.string.reset_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun EntrySurveyDialog(
    initialGoalMl: Int,
    onDismiss: () -> Unit,
    onApplyGoal: (Int) -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var selectedGoalKey by rememberSaveable { mutableStateOf(entryGoalOptions[1].key) }
    var selectedSupportKey by rememberSaveable { mutableStateOf(entrySupportOptions[1].key) }

    val selectedGoal = remember(selectedGoalKey) { entryGoalOptions.firstOrNull { it.key == selectedGoalKey } }
    val selectedSupport = remember(selectedSupportKey) { entrySupportOptions.firstOrNull { it.key == selectedSupportKey } }
    val suggestedGoal = remember(selectedGoal, selectedSupport, initialGoalMl) {
        ((selectedGoal?.baseGoalMl ?: initialGoalMl) + (selectedSupport?.goalDeltaMl ?: 0)).coerceIn(1_800, 3_000)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.22f))
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            TrackerGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(34.dp),
            ) {
                EntrySurveyHero(onDismiss = onDismiss)
                Spacer(Modifier.height(16.dp))
                EntrySurveyDots(step = step, total = 2)
                Spacer(Modifier.height(16.dp))

                AnimatedContent(targetState = step, label = "entrySurveyStep") { currentStep ->
                    when (currentStep) {
                        0 -> EntryGoalStep(
                            selectedKey = selectedGoalKey,
                            onSelect = { selectedGoalKey = it },
                        )
                        else -> EntrySupportStep(
                            selectedGoalLabel = selectedGoal?.title ?: "Daily balance",
                            selectedKey = selectedSupportKey,
                            suggestedGoal = suggestedGoal,
                            onSelect = { selectedSupportKey = it },
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (step > 0) {
                        TextButton(onClick = { step -= 1 }) {
                            Text("Back", color = TrackerMuted)
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }

                    TrackerPrimaryButton(
                        label = if (step == 0) "Continue" else "Start app",
                        onClick = {
                            if (step == 0) {
                                step = 1
                            } else {
                                onApplyGoal(suggestedGoal)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun EntrySurveyHero(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        TrackerMint.copy(alpha = 0.58f),
                        TrackerBlue.copy(alpha = 0.64f),
                        TrackerTeal.copy(alpha = 0.42f),
                    ),
                ),
            ),
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(CircleShape)
                .clickable(onClick = rememberTrackerTap(onClick = onDismiss)),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.84f),
        ) {
            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                Text("x", color = TrackerMuted, style = MaterialTheme.typography.labelLarge)
            }
        }

        EntrySurveyBlob(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun EntrySurveyBlob(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(width = 230.dp, height = 118.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(76.dp)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(TrackerBlue),
        )
        Box(modifier = Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 18.dp).size(72.dp).clip(CircleShape).background(TrackerBlue))
        Box(modifier = Modifier.align(Alignment.TopCenter).size(104.dp).clip(CircleShape).background(TrackerBlue))
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(end = 10.dp, top = 18.dp).size(72.dp).clip(CircleShape).background(TrackerBlue))
        Box(modifier = Modifier.align(Alignment.CenterStart).padding(start = 70.dp, top = 16.dp).size(12.dp).clip(CircleShape).background(TrackerInk))
        Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 70.dp, top = 16.dp).size(12.dp).clip(CircleShape).background(TrackerInk))
        Box(modifier = Modifier.align(Alignment.Center).padding(top = 18.dp).size(width = 28.dp, height = 12.dp).clip(RoundedCornerShape(99.dp)).background(TrackerInk))
    }
}

@Composable
private fun EntrySurveyDots(step: Int, total: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(width = if (index == step) 28.dp else 8.dp, height = 8.dp)
                    .clip(CircleShape)
                    .background(if (index == step) TrackerTeal else Color.White.copy(alpha = 0.74f)),
            )
        }
    }
}

@Composable
private fun EntryGoalStep(
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("What do you need most?", style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Serif, color = TrackerInk)
        Text("Pick the feeling that should guide your first start.", style = MaterialTheme.typography.bodyMedium, color = TrackerMuted)
        entryGoalOptions.forEach { option ->
            EntryOptionCard(
                title = option.title,
                subtitle = option.subtitle,
                accent = option.accent,
                selected = selectedKey == option.key,
                onClick = { onSelect(option.key) },
            )
        }
    }
}

@Composable
private fun EntrySupportStep(
    selectedGoalLabel: String,
    selectedKey: String,
    suggestedGoal: Int,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("How should the app feel?", style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Serif, color = TrackerInk)
        Text("This is the final in-app annotation before the tracker starts.", style = MaterialTheme.typography.bodyMedium, color = TrackerMuted)

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.76f),
            border = BorderStroke(1.dp, TrackerLine.copy(alpha = 0.92f)),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
                Text("Start profile", color = TrackerMuted, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Text(selectedGoalLabel, color = TrackerInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("$suggestedGoal ml for this session", color = TrackerBlueDeep, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        entrySupportOptions.forEach { option ->
            EntryOptionCard(
                title = option.title,
                subtitle = option.subtitle,
                accent = option.accent,
                selected = selectedKey == option.key,
                onClick = { onSelect(option.key) },
            )
        }
    }
}

@Composable
private fun EntryOptionCard(
    title: String,
    subtitle: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = rememberTrackerTap(onClick = onClick)),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) Color.White else Color(0xFFF8FBFC),
        border = BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.46f) else TrackerLine.copy(alpha = 0.92f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 8.dp, height = 46.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(accent),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TrackerInk, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TrackerMuted)
            }
            Surface(
                modifier = Modifier.size(26.dp),
                shape = CircleShape,
                color = if (selected) TrackerInk else Color.White,
                border = BorderStroke(1.dp, if (selected) TrackerInk else TrackerLine.copy(alpha = 0.92f)),
            ) {
                if (selected) {
                    Box(modifier = Modifier.fillMaxSize().padding(7.dp).background(Color.White, CircleShape))
                }
            }
        }
    }
}

private data class EntryGoalOption(
    val key: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val baseGoalMl: Int,
)

private data class EntrySupportOption(
    val key: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val goalDeltaMl: Int,
)

private val entryGoalOptions = listOf(
    EntryGoalOption(
        key = "habit",
        title = "Build a soft habit",
        subtitle = "Start gently and keep it easy to return every day.",
        accent = TrackerMint,
        baseGoalMl = 2_100,
    ),
    EntryGoalOption(
        key = "balance",
        title = "Keep daily balance",
        subtitle = "Stay aware of progress and land in a calm zone.",
        accent = TrackerBlue,
        baseGoalMl = 2_400,
    ),
    EntryGoalOption(
        key = "energy",
        title = "Feel a bit more energy",
        subtitle = "Use a slightly stronger rhythm through the day.",
        accent = TrackerTeal,
        baseGoalMl = 2_600,
    ),
)

private val entrySupportOptions = listOf(
    EntrySupportOption(
        key = "soft",
        title = "Soft rhythm",
        subtitle = "A calm pace with the least pressure.",
        accent = TrackerMint,
        goalDeltaMl = -150,
    ),
    EntrySupportOption(
        key = "steady",
        title = "Steady rhythm",
        subtitle = "A balanced pace for a normal day.",
        accent = TrackerBlue,
        goalDeltaMl = 0,
    ),
    EntrySupportOption(
        key = "active",
        title = "Active rhythm",
        subtitle = "A brighter push for a more focused start.",
        accent = TrackerTeal,
        goalDeltaMl = 200,
    ),
)
