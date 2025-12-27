package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

/**
 * Gradient Background - Green gradient for auth screens
 *
 * Usage:
 * MLGradientBackground {
 *     // Your content here
 * }
 */
@Composable
fun MLGradientBackground(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MLinkColors.GradientStart,
                        MLinkColors.GradientEnd
                    )
                )
            )
    ) {
        content()
    }
}