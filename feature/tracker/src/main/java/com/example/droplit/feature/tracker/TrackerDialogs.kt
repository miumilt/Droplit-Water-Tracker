package com.example.droplit.feature.tracker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.droplit.core.model.DrinkCatalog
import com.example.droplit.core.model.DrinkEntry

@Composable
internal fun NumberInputDialog(
    title: String,
    hint: String,
    supportingText: String,
    initialValue: Int,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var value by rememberSaveable(title) { mutableStateOf(initialValue.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { next -> value = next.filter(Char::isDigit) },
                    label = { Text(hint) },
                    supportingText = { Text(supportingText) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { value.toIntOrNull()?.let(onConfirm) }) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
internal fun DrinkPickerDialog(
    selectedKey: String,
    onDismiss: () -> Unit,
    onPickPreset: (DrinkEntry) -> Unit,
    onAddCustomDrink: () -> Unit,
) {
    val presets = DrinkCatalog.presets
    var currentKey by rememberSaveable { mutableStateOf(selectedKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.drink_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.drink_dialog_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                presets.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { drink ->
                            DrinkOptionTile(
                                label = drink.label,
                                emoji = drink.emoji,
                                accent = colorFromHex(drink.colorHex),
                                selected = currentKey == drink.key,
                                modifier = Modifier.weight(1f),
                            ) {
                                currentKey = drink.key
                            }
                        }
                    }
                }
                TextButton(onClick = onAddCustomDrink) {
                    Text(stringResource(R.string.drink_dialog_add_custom))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = presets.firstOrNull { it.key == currentKey } ?: DrinkCatalog.water
                    onPickPreset(selected)
                },
            ) {
                Text(stringResource(R.string.drink_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
internal fun CustomDrinkDialog(
    onDismiss: () -> Unit,
    onConfirm: (DrinkEntry) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var selectedColor by rememberSaveable { mutableStateOf("#4FB4FF") }
    val colors = listOf("#4FB4FF", "#FF8F57", "#78BF47", "#C57CFF", "#F25F8A", "#9B744C")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.custom_drink_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.custom_drink_name_hint)) },
                )
                Text(
                    text = stringResource(R.string.custom_drink_color_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    colors.forEach { hex ->
                        val selected = selectedColor == hex
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedColor = hex },
                            shape = RoundedCornerShape(999.dp),
                            color = colorFromHex(hex),
                            border = if (selected) BorderStroke(2.dp, Color.White) else null,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                            ) {}
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val safeName = name.trim().ifBlank { "My drink" }
                    val keyBase = safeName.lowercase().replace(" ", "_")
                    val entry = DrinkEntry(
                        key = "CUSTOM_${keyBase}_${selectedColor.removePrefix("#")}",
                        label = safeName,
                        colorHex = selectedColor,
                        emoji = "🥤",
                    )
                    onConfirm(entry)
                },
            ) {
                Text(stringResource(R.string.custom_drink_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun DrinkOptionTile(
    label: String,
    emoji: String,
    accent: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val background = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface

    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(shape = CircleShape, color = accent.copy(alpha = 0.2f)) {
                Text(
                    text = emoji,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(accent)
                    .padding(vertical = 1.5.dp),
            ) {}
        }
    }
}

private fun colorFromHex(hex: String): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(Color(0xFF3BA8FF))
}
