package com.example.droplit.feature.tracker

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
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
        OnboardingScreen { age, goalMl, usedSuggestion ->
            viewModel.completeOnboarding(
                age = age,
                goalMl = goalMl,
                usedSuggestion = usedSuggestion,
            )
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
