package com.example.droplit.feature.tracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
internal fun OnboardingScreen(
    onComplete: (age: Int, goalMl: Int, usedSuggestion: Boolean) -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var ageInput by rememberSaveable { mutableStateOf("25") }
    var goalInput by rememberSaveable { mutableStateOf("2400") }
    var usedSuggestion by rememberSaveable { mutableStateOf(false) }
    val age = ageInput.toIntOrNull()?.coerceIn(12, 90) ?: 25
    val recommendedGoal = remember(age) {
        when {
            age < 18 -> 1900
            age < 30 -> 2400
            age < 45 -> 2500
            age < 60 -> 2300
            else -> 2100
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A4D8A),
                        Color(0xFF101A2A),
                        Color(0xFF06090F),
                    ),
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OnboardingHeader(step = step)

            when (step) {
                0 -> {
                    OnboardingCard(
                        title = "How old are you?",
                        subtitle = "We use this only to suggest a safer daily hydration target.",
                    ) {
                        OutlinedTextField(
                            value = ageInput,
                            onValueChange = { ageInput = it.filter(Char::isDigit) },
                            singleLine = true,
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = "Supported range is 12-90 years.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF97A2B6),
                        )
                    }
                }

                1 -> {
                    OnboardingCard(
                        title = "What daily goal do you want?",
                        subtitle = "You can enter your own number or use a suggested value.",
                    ) {
                        OutlinedTextField(
                            value = goalInput,
                            onValueChange = { goalInput = it.filter(Char::isDigit) },
                            singleLine = true,
                            label = { Text("Goal in ml") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoalChip("$recommendedGoal ml suggestion", true) {
                                goalInput = recommendedGoal.toString()
                                usedSuggestion = true
                            }
                        }
                        Text(
                            text = "If you are unsure, use suggestion now and fine tune later.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF97A2B6),
                        )
                    }
                }

                else -> {
                    val goal = goalInput.toIntOrNull()?.coerceIn(1000, 6000) ?: recommendedGoal
                    OnboardingCard(
                        title = "Ready to start",
                        subtitle = "Check your setup and launch the tracker.",
                    ) {
                        SummaryRow("Age", "$age")
                        SummaryRow("Daily goal", "$goal ml")
                        SummaryRow("Goal source", if (usedSuggestion) "Suggested" else "Manual")
                        Text(
                            text = "You can change your target and drink presets anytime in Goals.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF97A2B6),
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (step > 0) {
                    Button(
                        onClick = { step -= 1 },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text("Back")
                    }
                }
                Button(
                    onClick = {
                        if (step < 2) {
                            step += 1
                        } else {
                            val finalGoal = goalInput.toIntOrNull()?.coerceIn(1000, 6000) ?: recommendedGoal
                            onComplete(age, finalGoal, usedSuggestion)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(if (step < 2) "Next" else "Start")
                }
            }
        }
    }
}

@Composable
private fun OnboardingHeader(step: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (index == step) 26.dp else 12.dp)
                        .background(
                            color = if (index == step) Color(0xFF2EA0FF) else Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                        ),
                )
            }
        }
        Text(
            text = "Profile Setup",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
private fun OnboardingCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0F1522).copy(alpha = 0.96f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF97A2B6))
                content()
            },
        )
    }
}

@Composable
private fun GoalChip(
    text: String,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (highlighted) Color(0xFF2EA0FF).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            color = if (highlighted) Color(0xFF5BB9FF) else Color(0xFF97A2B6),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color(0xFF97A2B6), style = MaterialTheme.typography.bodyMedium)
        Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
