package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Checkbox with label
 *
 * Usage:
 * MLCheckbox(
 *     checked = allowPayerAmount,
 *     onCheckedChange = { allowPayerAmount = it },
 *     label = "Let payer enter amount"
 * )
 */
@Composable
fun MLCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = MLinkSpacing.XSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = MLinkColors.Green500,
                uncheckedColor = MLinkColors.Gray400
            )
        )
        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
        Text(
            text = label,
            style = MLinkTypography.Body,
            color = MLinkColors.Gray700
        )
    }
}