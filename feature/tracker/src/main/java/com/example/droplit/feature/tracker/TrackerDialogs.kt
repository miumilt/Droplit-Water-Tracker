package com.example.droplit.feature.tracker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.text.font.FontFamily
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
        containerColor = Color.White.copy(alpha = 0.95f),
        shape = RoundedCornerShape(30.dp),
        title = {
            Text(
                text = title,
                color = TrackerInk,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Serif,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrackerMuted,
                )
                OutlinedTextField(
                    value = value,
                    onValueChange = { next -> value = next.filter(Char::isDigit) },
                    label = { Text(hint) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = trackerFieldColors(),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { value.toIntOrNull()?.let(onConfirm) }) {
                Text(confirmLabel, color = TrackerBlueDeep, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TrackerMuted)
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
        containerColor = Color.White.copy(alpha = 0.96f),
        shape = RoundedCornerShape(30.dp),
        title = {
            Text(
                text = stringResource(R.string.drink_dialog_title),
                color = TrackerInk,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Serif,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.drink_dialog_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrackerMuted,
                )
                presets.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        row.forEach { drink ->
                            DrinkOptionTile(
                                label = drink.label,
                                emoji = drink.emoji,
                                accent = trackerColorFromHex(drink.colorHex),
                                selected = currentKey == drink.key,
                                modifier = Modifier.weight(1f),
                            ) {
                                currentKey = drink.key
                            }
                        }
                    }
                }
                TextButton(onClick = onAddCustomDrink) {
                    Text(stringResource(R.string.drink_dialog_add_custom), color = TrackerBlueDeep, fontWeight = FontWeight.SemiBold)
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
                Text(stringResource(R.string.drink_dialog_confirm), color = TrackerBlueDeep, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TrackerMuted)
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
        containerColor = Color.White.copy(alpha = 0.96f),
        shape = RoundedCornerShape(30.dp),
        title = {
            Text(
                text = stringResource(R.string.custom_drink_title),
                color = TrackerInk,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Serif,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.custom_drink_name_hint)) },
                    colors = trackerFieldColors(),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.custom_drink_color_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrackerMuted,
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
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedColor = hex },
                            shape = RoundedCornerShape(999.dp),
                            color = trackerColorFromHex(hex),
                            border = if (selected) BorderStroke(2.dp, TrackerInk) else null,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.82f)) {
                                        Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                            Text("OK", color = TrackerInk, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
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
                Text(stringResource(R.string.custom_drink_confirm), color = TrackerBlueDeep, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TrackerMuted)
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
    val borderColor = if (selected) accent else TrackerLine
    val background = if (selected) accent.copy(alpha = 0.16f) else Color(0xFFF9FBFF)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(shape = CircleShape, color = accent.copy(alpha = 0.18f)) {
                Text(
                    text = emoji,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TrackerInk,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
        }
    }
}
