package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Icon Button - Circular button with icon
 *
 * Usage:
 * MLIconButton(
 *     onClick = { },
 *     icon = { Icon(...) }
 * )
 */
@Composable
fun MLIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    backgroundColor: Color = MLinkColors.Green500,
    size: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(MLinkShapes.Circle)
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}


@Composable
fun MLIconButton(
    onClick: () -> Unit,
    backgroundColor: Color = MLinkColors.Gray100,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .background(color = backgroundColor, shape = MLinkShapes.Small)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}