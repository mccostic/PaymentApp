package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Icon Circle - Circular icon container for branding
 *
 * Usage:
 * MLIconCircle(
 *     size = 80.dp,
 *     backgroundColor = MoneyLinkColors.White
 * ) {
 *     Icon(...)
 * }
 */
@Composable
fun MLIconCircle(
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    backgroundColor: Color = MLinkColors.White,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
        content = content
    )
}
