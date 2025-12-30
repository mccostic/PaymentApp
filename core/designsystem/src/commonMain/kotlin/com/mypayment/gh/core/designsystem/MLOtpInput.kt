package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Modern OTP Input Component
 *
 * Features:
 * - Individual boxes for each digit
 * - Auto-focus and keyboard management
 * - Visual feedback for filled/empty states
 * - Support for light/dark backgrounds
 * - Customizable length (default 6)
 *
 * Usage:
 * ```
 * MLOtpInput(
 *     value = otpCode,
 *     onValueChange = { otpCode = it },
 *     length = 6,
 *     onWhiteBackground = false,
 *     enabled = !isLoading
 * )
 * ```
 */
@Composable
fun MLOtpInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    enabled: Boolean = true,
    onWhiteBackground: Boolean = true,
    onComplete: (() -> Unit)? = null
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val passwordTransformation = remember {
        PasswordVisualTransformation('*')
    }
    // Auto-focus on mount
    LaunchedEffect(Unit) {
        if (enabled) {
            focusRequester.requestFocus()
        }
    }

    // Trigger completion callback when filled
    LaunchedEffect(value) {
        if (value.length == length) {
            keyboardController?.hide()
            onComplete?.invoke()
        }
    }

    BasicTextField(
        value = value,
        onValueChange = { newValue ->
            // Only accept digits and limit to length
            val filtered = newValue.filter { it.isDigit() }.take(length)
            onValueChange(filtered)
        },
        visualTransformation = passwordTransformation,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                keyboardController?.hide()
            }
        ),
        cursorBrush = SolidColor(
            if (onWhiteBackground) MLinkColors.Green500 else MLinkColors.White
        ),
        decorationBox = {
            val transformedText = passwordTransformation
                .filter(AnnotatedString(value))
                .text
                .text
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val spacing = 12.dp
                val totalSpacing = spacing * (length - 1)
                val boxSize = (maxWidth - totalSpacing) / length

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(length) { index ->
                        OtpDigitBox(
                            digit = transformedText.getOrNull(index)?.toString() ?: "",
                            isFocused = value.length == index && enabled,
                            isFilled = index < value.length,
                            onWhiteBackground = onWhiteBackground,
                            enabled = enabled,
                            size = boxSize
                        )
                    }
                }
            }
        }
    )
}

/**
 * Individual OTP Digit Box
 */
@Composable
private fun OtpDigitBox(
    digit: String,
    isFocused: Boolean,
    isFilled: Boolean,
    onWhiteBackground: Boolean,
    enabled: Boolean,
    size: Dp
) {
    val backgroundColor = when {
        !enabled -> if (onWhiteBackground) MLinkColors.Gray50 else MLinkColors.White.copy(alpha = 0.1f)
        onWhiteBackground -> MLinkColors.White
        else -> MLinkColors.White.copy(alpha = 0.15f)
    }

    val borderColor = when {
        !enabled -> Color.Transparent
        isFocused -> if (onWhiteBackground) MLinkColors.Green500 else MLinkColors.White
        isFilled -> if (onWhiteBackground) MLinkColors.Green400 else MLinkColors.Green200
        else -> if (onWhiteBackground) MLinkColors.Gray200 else MLinkColors.White.copy(alpha = 0.3f)
    }

    val textColor = when {
        !enabled -> MLinkColors.Gray400
        onWhiteBackground -> MLinkColors.Gray900
        else -> MLinkColors.White
    }

    Box(
        modifier = Modifier
            .size(size)
            .border(
                width = 2.dp,
                color = borderColor,
                shape = MLinkShapes.Medium
            )
            .then(
                if (onWhiteBackground) {
                    Modifier
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Background box for styling
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (backgroundColor != Color.Transparent) {
                        Modifier.background(
                            color = backgroundColor,
                            shape = MLinkShapes.Medium
                        )
                    } else {
                        Modifier
                    }
                )
        )

        // Digit text
        Text(
            text = digit,
            style = MLinkTypography.Heading2.copy(
                color = textColor,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.align(Alignment.Center)
        )

        // Blinking cursor when focused
        if (isFocused && digit.isEmpty()) {
            BlinkingCursor(
                color = if (onWhiteBackground) MLinkColors.Green500 else MLinkColors.White
            )
        }
    }
}

/**
 * Blinking cursor animation
 */
@Composable
private fun BlinkingCursor(color: Color) {
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(500)
            visible = !visible
        }
    }

    if (visible) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(24.dp)
                .background(color)
        )

    }
}

// Alternative: Underline Style OTP Input
/**
 * Underline-style OTP Input (Alternative design)
 *
 * Usage:
 * ```
 * MLOtpInputUnderline(
 *     value = otpCode,
 *     onValueChange = { otpCode = it },
 *     length = 6,
 *     onWhiteBackground = false
 * )
 * ```
 */
@Composable
fun MLOtpInputUnderline(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    enabled: Boolean = true,
    onWhiteBackground: Boolean = true,
    onComplete: (() -> Unit)? = null
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        if (enabled) {
            focusRequester.requestFocus()
        }
    }

    LaunchedEffect(value) {
        if (value.length == length) {
            keyboardController?.hide()
            onComplete?.invoke()
        }
    }

    BasicTextField(
        value = value,
        onValueChange = { newValue ->
            val filtered = newValue.filter { it.isDigit() }.take(length)
            onValueChange(filtered)
        },
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                keyboardController?.hide()
            }
        ),
        cursorBrush = SolidColor(
            if (onWhiteBackground) MLinkColors.Green500 else MLinkColors.White
        ),
        decorationBox = {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val spacing = 12.dp
                val totalSpacing = spacing * (length - 1)
                val boxSize = (maxWidth - totalSpacing) / length

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(length) { index ->
                        OtpDigitBox(
                            digit = value.getOrNull(index)?.toString() ?: "",
                            isFocused = value.length == index && enabled,
                            isFilled = index < value.length,
                            onWhiteBackground = onWhiteBackground,
                            enabled = enabled,
                            size = boxSize
                        )
                    }
                }
            }
        }

    )
}

@Composable
private fun OtpDigitUnderline(
    digit: String,
    isFocused: Boolean,
    isFilled: Boolean,
    onWhiteBackground: Boolean,
    enabled: Boolean
) {
    val textColor = when {
        !enabled -> MLinkColors.Gray400
        onWhiteBackground -> MLinkColors.Gray900
        else -> MLinkColors.White
    }

    val underlineColor = when {
        !enabled -> MLinkColors.Gray300
        isFocused -> if (onWhiteBackground) MLinkColors.Green500 else MLinkColors.White
        isFilled -> if (onWhiteBackground) MLinkColors.Green400 else MLinkColors.Green200
        else -> if (onWhiteBackground) MLinkColors.Gray300 else MLinkColors.White.copy(alpha = 0.4f)
    }

    androidx.compose.foundation.layout.Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.size(width = 40.dp, height = 56.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = digit,
                style = MLinkTypography.Heading1.copy(
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            )

            if (isFocused && digit.isEmpty()) {
                BlinkingCursor(
                    color = if (onWhiteBackground) MLinkColors.Green500 else MLinkColors.White
                )
            }
        }

        // Underline
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp)
                .background(underlineColor)
        )

    }
}