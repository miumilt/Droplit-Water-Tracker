package com.example.droplit.feature.tracker

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val EntryFlowSteps = 2

private enum class AuthMethod(
    val title: String,
    val badge: String,
    val accent: Color,
) {
    Google("Google", "G", Color(0xFF4285F4)),
    Apple("Apple", "A", Color(0xFF111111)),
}

@Composable
internal fun OnboardingScreen(
    onComplete: (goalMl: Int) -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var selectedAuthKey by rememberSaveable { mutableStateOf<String?>(null) }

    TrackerBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            if (step == 0) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    EntryFlowHeader(
                        step = step,
                        total = EntryFlowSteps,
                        onBack = { if (step > 0) step -= 1 },
                    )
                }
                Spacer(Modifier.height(18.dp))
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "entryFlowStep",
            ) { currentStep ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = if (currentStep == 0) 20.dp else 0.dp),
                ) {
                    when (currentStep) {
                        0 -> JourneyStep()
                        else -> SignInStep(
                            selectedAuth = selectedAuthKey,
                            onSelect = { selectedAuthKey = it },
                            onBack = { step = 0 },
                            onNext = { onComplete(2_400) },
                        )
                    }
                }
            }

            if (step == 0) {
                Spacer(Modifier.height(12.dp))
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    OnboardingDots(step = step, total = EntryFlowSteps)
                }
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier.navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TrackerPrimaryButton(
                        label = "Start journey",
                        onClick = { step = 1 },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = Icons.Default.AutoAwesome,
                    )
                    TextButton(onClick = rememberTrackerTap { onComplete(2_400) }) {
                        Text("Skip", color = TrackerMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryFlowHeader(
    step: Int,
    total: Int,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (step > 0) {
            Surface(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(onClick = rememberTrackerTap(onClick = onBack)),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.62f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TrackerInk,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            Spacer(Modifier.size(42.dp))
        }

        Text(
            text = "droplit.",
            style = MaterialTheme.typography.labelLarge,
            color = TrackerMuted,
            fontWeight = FontWeight.Medium,
        )

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.White.copy(alpha = 0.62f),
        ) {
            Text(
                text = "${step + 1}/$total",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelLarge,
                color = TrackerInk,
            )
        }
    }
}

@Composable
private fun EntryFlowActions(
    enabled: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = rememberTrackerTap(onClick = onBack)),
            shape = RoundedCornerShape(22.dp),
            color = Color.White.copy(alpha = 0.62f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TrackerInk,
                )
            }
        }

        TrackerPrimaryButton(
            label = "Continue",
            onClick = { if (enabled) onNext() },
            modifier = Modifier.weight(1f),
            containerColor = if (enabled) TrackerInk else TrackerInk.copy(alpha = 0.44f),
        )
    }
}

@Composable
private fun JourneyStep() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        JourneyIllustration()
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Start your journey",
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.SemiBold,
            color = TrackerInk,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "A calm place to track water.",
            style = MaterialTheme.typography.bodyMedium,
            color = TrackerMuted.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun JourneyIllustration() {
    Box(
        modifier = Modifier.size(width = 250.dp, height = 300.dp),
        contentAlignment = Alignment.Center,
    ) {
        AccentBubble(modifier = Modifier.align(Alignment.TopEnd).offset(x = (-2).dp, y = 30.dp), color = TrackerMint)
        AccentBubble(modifier = Modifier.align(Alignment.CenterStart).offset(x = (-4).dp, y = 8.dp), color = TrackerBlue)
        StoryCard(modifier = Modifier.align(Alignment.TopCenter).rotate(-4f))
        StoryCard(modifier = Modifier.align(Alignment.Center).rotate(6f), highlighted = true)
        StoryCard(modifier = Modifier.align(Alignment.Center).offset(y = 56.dp).rotate(-9f))
    }
}

@Composable
private fun AccentBubble(modifier: Modifier = Modifier, color: Color) {
    Surface(modifier = modifier.size(42.dp), shape = CircleShape, color = Color.White) {
        Box(contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun StoryCard(modifier: Modifier = Modifier, highlighted: Boolean = false) {
    Surface(
        modifier = modifier.size(width = 170.dp, height = 210.dp),
        shape = RoundedCornerShape(34.dp),
        color = Color.White.copy(alpha = 0.58f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 54.dp, height = 46.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(TrackerBlue.copy(alpha = 0.88f)),
            ) {
                Box(modifier = Modifier.offset(x = 13.dp, y = 13.dp).size(8.dp).clip(CircleShape).background(TrackerInk))
                Box(modifier = Modifier.offset(x = 33.dp, y = 13.dp).size(8.dp).clip(CircleShape).background(TrackerInk))
                Canvas(modifier = Modifier.align(Alignment.BottomCenter).width(16.dp).height(10.dp).offset(y = (-10).dp)) {
                    val mouth = Path().apply {
                        moveTo(size.width * 0.1f, size.height * 0.2f)
                        quadraticBezierTo(size.width * 0.5f, size.height * 0.9f, size.width * 0.9f, size.height * 0.2f)
                    }
                    drawPath(path = mouth, color = TrackerInk, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("14 answers", style = MaterialTheme.typography.bodySmall, color = TrackerMuted)
                    Text("380 views", style = MaterialTheme.typography.bodySmall, color = TrackerMuted)
                }
                StoryLine(widthFraction = 0.92f, highlighted = highlighted)
                StoryLine(widthFraction = 0.74f)
                StoryLine(widthFraction = 0.58f)
            }
        }
    }
}

@Composable
private fun StoryLine(widthFraction: Float, highlighted: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(14.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (highlighted) TrackerBlue.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.56f)),
    )
}

@Composable
private fun SignInStep(
    selectedAuth: String?,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    CompanionCard(
        selectedAuth = selectedAuth,
        onSelect = onSelect,
        onBack = onBack,
        onNext = onNext,
    )
}

@Composable
private fun CompanionCard(
    selectedAuth: String?,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.sign_in_companion),
            contentDescription = null,
            modifier = Modifier
                .size(width = 400.dp, height = 400.dp)
                .graphicsLayer(
                    scaleX = 1.7f,
                    scaleY = 1.7f,
                    transformOrigin = TransformOrigin(1f, 0f)
                )
                .align(Alignment.TopEnd)
                .offset(x = 120.dp, y = (-80).dp)
                .rotate(-35f),
            contentScale = ContentScale.Fit,
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(Modifier.height(350.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(30.dp),
                color = Color.White.copy(alpha = 0.98f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "How would you like to\nsign in?",
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Serif,
                            color = TrackerInk,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Choose your service",
                            style = MaterialTheme.typography.bodySmall,
                            color = TrackerMuted.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                        )
                        EntryInputCard(
                            label = "Enter email to start",
                            placeholder = "ex: johndoe@gmail.com",
                            icon = Icons.Default.Email,
                        )
                        AuthDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SignInMethodCard(
                                method = AuthMethod.Google,
                                selected = selectedAuth == AuthMethod.Google.name,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelect(AuthMethod.Google.name) },
                            )
                            SignInMethodCard(
                                method = AuthMethod.Apple,
                                selected = selectedAuth == AuthMethod.Apple.name,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelect(AuthMethod.Apple.name) },
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Box(modifier = Modifier.navigationBarsPadding()) {
                        EntryFlowActions(
                            enabled = selectedAuth != null,
                            onBack = onBack,
                            onNext = onNext,
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun SignInMethodCard(
    method: AuthMethod,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = rememberTrackerTap(onClick = onClick)),
        shape = RoundedCornerShape(26.dp),
        color = if (selected) Color.White else Color(0xFFF8FBFC),
        border = BorderStroke(1.dp, if (selected) TrackerBlueDeep.copy(alpha = 0.30f) else TrackerLine.copy(alpha = 0.92f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(30.dp),
                shape = CircleShape,
                color = method.accent.copy(alpha = 0.14f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(method.badge, color = method.accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = method.title,
                style = MaterialTheme.typography.titleSmall,
                color = TrackerInk,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun EntryInputCard(
    label: String,
    placeholder: String,
    icon: ImageVector,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TrackerMuted.copy(alpha = 0.84f),
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.dp, TrackerBlue.copy(alpha = 0.22f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF2F7F8),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = TrackerMuted, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrackerMuted.copy(alpha = 0.78f),
                )
            }
        }
    }
}

@Composable
private fun AuthDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f).height(1.dp).background(TrackerLine.copy(alpha = 0.92f)))
        Text(
            text = "OR CONTINUE WITH",
            style = MaterialTheme.typography.labelSmall,
            color = TrackerMuted.copy(alpha = 0.72f),
        )
        Box(modifier = Modifier.weight(1f).height(1.dp).background(TrackerLine.copy(alpha = 0.92f)))
    }
}

@Composable
private fun OnboardingDots(
    step: Int,
    total: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .height(8.dp)
                    .width(if (index == step) 28.dp else 8.dp)
                    .clip(CircleShape)
                    .background(if (index == step) TrackerMint else Color.White.copy(alpha = 0.72f)),
            )
        }
    }
}
