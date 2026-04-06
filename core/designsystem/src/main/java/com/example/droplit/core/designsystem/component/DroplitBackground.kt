package com.example.droplit.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.droplit.core.designsystem.theme.Cloud50
import com.example.droplit.core.designsystem.theme.Mint200
import com.example.droplit.core.designsystem.theme.Ocean300
import com.example.droplit.core.designsystem.theme.Ocean700
import com.example.droplit.core.designsystem.theme.Ocean800
import com.example.droplit.core.designsystem.theme.Ocean900

@Composable
fun DroplitBackground(
    modifier: Modifier = Modifier,
    darkTheme: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    val baseBrush = if (darkTheme) {
        Brush.verticalGradient(
            colors = listOf(Ocean900, Ocean800, Ocean700),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Cloud50, Color.White, Mint200),
        )
    }
    val glowBrush = if (darkTheme) {
        Brush.radialGradient(
            colors = listOf(Ocean300.copy(alpha = 0.28f), Color.Transparent),
            radius = 1_200f,
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Ocean300.copy(alpha = 0.18f), Color.Transparent),
            radius = 1_000f,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBrush),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(glowBrush),
        )
        content()
    }
}
