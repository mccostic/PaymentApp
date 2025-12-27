package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Tab Item - For navigation tabs
 *
 * Usage:
 * MLTabItem(
 *     text = "Request Money",
 *     selected = activeTab == "create",
 *     onClick = { activeTab = "create" }
 * )
 */
@Composable
fun MLTabItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = MLinkSpacing.Medium, horizontal = MLinkSpacing.MediumLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = text,
            style = MLinkTypography.Body.copy(fontWeight = FontWeight.Medium),
            color = if (selected) MLinkColors.Green600 else MLinkColors.Gray500
        )
        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MLinkColors.Green600)
            )
        }
    }
}