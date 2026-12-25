package org.mypayment.gh.feature.request.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.*

@Composable
fun EmptyStateCard(
    icon: Painter,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    MLCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.XLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = MLinkColors.Gray300,
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = title,
                style = MLinkTypography.BodyLarge,
                color = MLinkColors.Gray700,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MLinkTypography.Body,
                color = MLinkColors.Gray500,
                textAlign = TextAlign.Center
            )
        }
    }
}
