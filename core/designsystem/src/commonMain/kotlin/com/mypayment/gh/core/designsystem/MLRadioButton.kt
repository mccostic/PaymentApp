package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Radio button with label
 *
 * Usage:
 * MLRadioButton(
 *     selected = selectedOption == "bank",
 *     onClick = { selectedOption = "bank" },
 *     label = "Bank Account"
 * )
 */
@Composable
fun MLRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = MLinkSpacing.Small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = MLinkColors.Green500,
                unselectedColor = MLinkColors.Gray300
            )
        )
        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
        Text(
            text = label,
            style = MLinkTypography.Body,
            color = MLinkColors.Gray900
        )
    }
}
