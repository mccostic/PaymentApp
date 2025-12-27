package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Info Card - For displaying informational messages
 *
 * Usage:
 * MLInfoCard(
 *     message = "Select an account to receive payments"
 * )
 */
@Composable
fun MLInfoCard(
    message: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MLinkColors.Blue50,
    borderColor: Color = MLinkColors.Blue200,
    textColor: Color = MLinkColors.Blue800
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MLinkShapes.Medium,
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MLinkColors.Blue500)
            )
            Spacer(modifier = Modifier.width(MLinkSpacing.Small))
            Text(
                text = message,
                style = MLinkTypography.BodySmall,
                color = textColor
            )
        }
    }
}