package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MLinkTypography.BodyLarge,
                color = MLinkColors.Gray400
            )
        },
        leadingIcon = {
            Text(
                text = prefix,
                style = MLinkTypography.BodyLarge,
                color = MLinkColors.Gray400
            )
        },
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        textStyle = MLinkTypography.BodyLarge,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MLinkColors.Green500,
            unfocusedBorderColor = MLinkColors.Gray200,
            focusedContainerColor = MLinkColors.White,
            unfocusedContainerColor = MLinkColors.White
        ),
        shape = MLinkShapes.Large
    )
}