package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


/**
 * Selectable Card - For account selection
 *
 * Usage:
 * MLSelectableCard(
 *     selected = selectedAccount?.id == account.id,
 *     onClick = { selectedAccount = account },
 *     title = "MTN Mobile Money 1234",
 *     subtitle = "Primary account",
 *     leadingIcon = { Icon(...) }
 * )
 */
@Composable
fun MLSelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MLinkShapes.Medium,
        border = BorderStroke(
            width = 2.dp,
            color = if (selected) MLinkColors.Green500 else MLinkColors.Gray200
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MLinkColors.Green100.copy(alpha = 0.3f) else MLinkColors.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MLinkTypography.BodyMedium,
                    color = MLinkColors.Gray900
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(MLinkSpacing.XXSmall))
                    Text(
                        text = subtitle,
                        style = MLinkTypography.BodySmall,
                        color = MLinkColors.Gray600
                    )
                }
            }

            if (trailingIcon != null) {
                trailingIcon()
            }
        }
    }
}
