package org.mypayment.gh.feature.request.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.*

@Composable
fun InfoBanner(
    message: String,
    icon: Painter,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MLinkColors.Blue50,
                shape = MLinkShapes.Medium
            )
            .padding(MLinkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MLinkSpacing.Small)
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = MLinkColors.Blue600,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = message,
            style = MLinkTypography.BodySmall,
            color = MLinkColors.Blue800
        )
    }
}
