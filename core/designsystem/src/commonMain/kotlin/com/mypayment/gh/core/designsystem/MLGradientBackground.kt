package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

@Composable
fun MLGradientBackground(
    content: @Composable () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900
    val gradientColors = if (isDark)
        listOf(MLinkColors.Dark800, MLinkColors.Dark900)
    else
        listOf(MLinkColors.GradientStart, MLinkColors.GradientEnd)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = gradientColors))
    ) {
        content()
    }
}