package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight

/**
 * Status Badge - For transaction status
 *
 * Usage:
 * MLStatusBadge(
 *     text = "Paid",
 *     status = BadgeStatus.Success,
 *     icon = { Icon(...) }
 * )
 */
@Composable
fun MLStatusBadge(
    text: String,
    status: BadgeStatus,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    val (backgroundColor, textColor) = when (status) {
        BadgeStatus.Success -> MLinkColors.Green100 to MLinkColors.Green600.copy(alpha = 0.8f)
        BadgeStatus.Warning -> MLinkColors.Yellow100 to MLinkColors.Yellow800
        BadgeStatus.Info -> MLinkColors.Blue50 to MLinkColors.Blue800
    }

    Row(
        modifier = modifier
            .clip(MLinkShapes.Circle)
            .background(backgroundColor)
            .padding(horizontal = MLinkSpacing.Small, vertical = MLinkSpacing.XXSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            icon()
            Spacer(modifier = Modifier.width(MLinkSpacing.XXSmall))
        }
        Text(
            text = text,
            style = MLinkTypography.Caption.copy(fontWeight = FontWeight.Medium),
            color = textColor
        )
    }
}


enum class BadgeStatus {
    Success, Warning, Info
}