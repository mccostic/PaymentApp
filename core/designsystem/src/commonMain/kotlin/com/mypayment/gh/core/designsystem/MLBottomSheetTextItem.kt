package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Default item layout for simple text items
 */
@Composable
fun MLBottomSheetTextItem(
    text: String,
    icon: androidx.compose.ui.graphics.painter.Painter? = null,
    color: Color? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MLinkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
    ) {
        if (color != null) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(color = color, shape = MLinkShapes.Small)
            )
        }

        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = MLinkColors.Gray600,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = text,
            style = MLinkTypography.BodyLarge,
            color = MLinkColors.Gray900
        )
    }
}