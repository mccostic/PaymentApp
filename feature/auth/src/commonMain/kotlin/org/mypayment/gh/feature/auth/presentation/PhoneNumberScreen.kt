package org.mypayment.gh.feature.auth.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialog
import com.mypayment.gh.core.designsystem.MLGradientBackground
import com.mypayment.gh.core.designsystem.MLIconCircle
import com.mypayment.gh.core.designsystem.MLPrimaryButton
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow

/**
 * Phone Number Screen integrated with ViewModel
 */
@Composable
fun PhoneNumberScreen(
    state: PhoneNumberState,
    effect: Flow<PhoneNumberEffect>,
    commonEffect: Flow<CommonEffect>,
    onNavigateToVerification: (String) -> Unit,
    modifier: Modifier = Modifier,
    action: (PhoneNumberIntent) -> Unit = {},
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        effect.collect { effect ->
            when (effect) {
                is PhoneNumberEffect.NavigateToVerification -> {
                    action(PhoneNumberIntent.ShowDialog(message = "Verification code successfully sent to ${effect.phoneNumber}", title = "Success"))

                    onNavigateToVerification(effect.phoneNumber)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        commonEffect.collect { commonEffect ->
            // Handle common effects like network errors, unauthorized, etc.
            when (commonEffect) {
                is CommonEffect.NetworkIssue -> {
                    // Show network error UI
                    print("Show network error UI")
                    action(PhoneNumberIntent.ShowDialog(message = "Network error"))
                }
                is CommonEffect.Toast -> {
                    // Show toast message
                    print("Show toast message ${commonEffect.message}")
                    action(PhoneNumberIntent.ShowDialog(message = commonEffect.message))
                }
                else -> {
                    // Handle other common effects
                    print("Handle other common effects")
                    action(PhoneNumberIntent.ShowDialog(message = state.error))
                }
            }
        }
    }

    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900
    val subtitleColor = if (isDark) MLinkColors.Green400 else MLinkColors.Green100

    MLGradientBackground {
        Box(
            modifier = modifier.fillMaxSize().clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                focusManager.clearFocus()
            },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.Large),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo and Branding
                MLIconCircle(
                    size = 80.dp,
                    backgroundColor = MLinkColors.White
                ) {
                    Icon(
                        painter = MLinkIcons.Send(),
                        contentDescription = "MLink Logo",
                        tint = MLinkColors.Green500,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(MLinkSpacing.Large))

                Text(
                    text = "MoneyLink",
                    style = MLinkTypography.Heading1.copy(color = Color.White),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.Small))

                Text(
                    text = "Simple payment requests",
                    style = MLinkTypography.Body.copy(color = subtitleColor),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.XXLarge))

                // Phone Number Input
                MLTextField(
                    value = state.phoneNumber,
                    onValueChange = {
                        action(PhoneNumberIntent.PhoneNumberChanged(it))
                    },
                    onDone = {
                        focusManager.clearFocus()
                    },
                    imeAction = ImeAction.Done,
                    placeholder = "Phone number",
                    leadingIcon = {
                        Icon(
                            painter = MLinkIcons.Phone(),
                            contentDescription = "Phone",
                            tint = MLinkColors.Gray400,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    keyboardType = KeyboardType.Number,
                    onWhiteBackground = false,
                    enabled = !state.loading
                )

                // Error Message
                if (state.error != null && !state.showErrorDialog) {
                    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                    Text(
                        text = state.error,
                        style = MLinkTypography.BodySmall,
                        color = MLinkColors.Red500,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(MLinkSpacing.MediumLarge))

                // Send Code Button
                MLPrimaryButton(
                    text = if (state.loading) "Sending..." else "Send verification code",
                    onClick = {
                        focusManager.clearFocus()
                        action(PhoneNumberIntent.Submit)
                    },
                    enabled = state.phoneNumber.isNotBlank() && !state.loading
                )
            }
        }
    }

    ErrorDialog(
        showDialog = state.showErrorDialog,
        title = state.title ?: "Sorry!",
        message = state.error ?: "Invalid credentials",
        onDismiss = { action(PhoneNumberIntent.HideDialog) }
    )
}
