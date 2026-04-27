package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Text Field with Prefix - For currency amounts
 *
 * Usage:
 * MLTextFieldWithPrefix(
 *     value = amount,
 *     onValueChange = { amount = it },
 *     placeholder = "0.00",
 *     prefix = "₵"
 * )
 */
@Composable
fun MLTextFieldWithPrefix(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    prefix: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Decimal
) {
    val containerColor = MaterialTheme.colorScheme.surfaceVariant
    val textColor = MaterialTheme.colorScheme.onSurface
    val hintColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(text = placeholder, style = MLinkTypography.BodyLarge, color = hintColor)
        },
        leadingIcon = {
            Text(text = prefix, style = MLinkTypography.BodyLarge, color = hintColor)
        },
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        textStyle = MLinkTypography.BodyLarge,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MLinkColors.Green500,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedTextColor = textColor,
            unfocusedTextColor = textColor,
            cursorColor = MLinkColors.Green500
        ),
        shape = MLinkShapes.Large
    )
}