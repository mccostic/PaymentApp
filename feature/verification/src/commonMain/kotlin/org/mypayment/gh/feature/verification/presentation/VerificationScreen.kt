package org.mypayment.gh.feature.verification.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialog
import com.mypayment.gh.core.designsystem.ErrorDialogHost
import com.mypayment.gh.core.designsystem.MLGradientBackground
import com.mypayment.gh.core.designsystem.MLIconCircle
import com.mypayment.gh.core.designsystem.MLOtpInput
import com.mypayment.gh.core.designsystem.MLOutlinedButton
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.asString
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.mvi.toUserMessage
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.attempts_remaining
import paymentapp.core.designsystem.generated.resources.enter_verification_code
import paymentapp.core.designsystem.generated.resources.invalid_credentials
import paymentapp.core.designsystem.generated.resources.new_code_sent_successfully
import paymentapp.core.designsystem.generated.resources.phone
import paymentapp.core.designsystem.generated.resources.resend_code
import paymentapp.core.designsystem.generated.resources.sending
import paymentapp.core.designsystem.generated.resources.sent_to
import paymentapp.core.designsystem.generated.resources.sorry

/**
 * Verification Screen integrated with ViewModel
 *   state: PhoneNumberState,
 *     effect: Flow<PhoneNumberEffect>,
 *     commonEffect: Flow<CommonEffect>,
 *     onNavigateToVerification: (String) -> Unit,
 *     modifier: Modifier = Modifier,
 *     action: (PhoneNumberIntent) -> Unit = {},
 */

@Suppress("unused")
@Composable
fun VerificationScreen(
    state: VerificationState,
    effect: Flow<VerificationEffect>,
    commonEffect: Flow<CommonEffect>,
    action: (VerificationIntent) -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToCompleteSignup: (signupTicket: String, phoneNumber: String) -> Unit = { _, _ -> },
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        effect.collect { effect ->
            when (effect) {
                is VerificationEffect.NavigateToCompleteSignup -> {
                    onNavigateToCompleteSignup(effect.signupTicket, effect.phoneNumber)
                }
                VerificationEffect.NavigateToDashboard -> {
                    onNavigateToDashboard()
                }
                is VerificationEffect.ShowResendSuccess -> {
                    // Show success toast/snackbar
                }
            }
        }
    }

    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900
    val subtitleColor = if (isDark) MLinkColors.Green400 else MLinkColors.Green100

    MLGradientBackground {
        Box(
            modifier = modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    focusManager.clearFocus()
                }
                // The space left above the keyboard and between the system bars.
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(MLinkSpacing.Large),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                MLIconCircle(
                    size = 80.dp,
                    backgroundColor = MLinkColors.White
                ) {
                    Icon(
                        painter = MLinkIcons.Phone(),
                        contentDescription = stringResource(Res.string.phone),
                        tint = MLinkColors.Green500,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(MLinkSpacing.Large))

                Text(
                    text = stringResource(Res.string.enter_verification_code),
                    style = MLinkTypography.Heading2.copy(color = Color.White),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.Small))

                Text(
                    text = stringResource(Res.string.sent_to, state.phoneNumber),
                    style = MLinkTypography.Body.copy(color = subtitleColor),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.XXLarge))

                MLOtpInput(
                    value = state.verificationCode,
                    onValueChange = {
                        action(VerificationIntent.CodeChanged(it))
                    },
                    length = 6,
                    onWhiteBackground = false,
                    enabled = !state.loading && !state.resendLoading,
                    onComplete = {
                        // Optionally auto-submit when all digits are entered
                        action(VerificationIntent.Submit)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Error Message
                if (state.error != null) {
                    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.error.asString(),
                            style = MLinkTypography.BodySmall,
                            color = MLinkColors.Red500,
                            textAlign = TextAlign.Center
                        )
                        if (state.attemptsRemaining != null) {
                            Text(
                                text = pluralStringResource(
                                    Res.plurals.attempts_remaining,
                                    state.attemptsRemaining,
                                    state.attemptsRemaining
                                ),
                                style = MLinkTypography.Caption,
                                color = MLinkColors.Red500,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Success Message
                if (state.resendSuccess) {
                    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                    Text(
                        text = stringResource(Res.string.new_code_sent_successfully),
                        style = MLinkTypography.BodySmall,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(MLinkSpacing.MediumLarge))

                // Resend Code Button
                MLOutlinedButton(
                    text = if (state.resendLoading) stringResource(Res.string.sending) else stringResource(Res.string.resend_code),
                    onClick = {
                        action(VerificationIntent.ResendCode)
                    },
                    enabled = !state.loading && !state.resendLoading
                )
            }
        }
    }

    ErrorDialog(
        showDialog = state.showErrorDialog,
        title = state.title?.asString() ?: stringResource(Res.string.sorry),
        message = state.error?.asString() ?: stringResource(Res.string.invalid_credentials),
        onDismiss = { action(VerificationIntent.HideDialog) }
    )

    ErrorDialogHost(events = commonEffect) { it.toUserMessage() }
}
