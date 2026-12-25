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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialog
import com.mypayment.gh.core.designsystem.ErrorDialogHost
import com.mypayment.gh.core.designsystem.FlagBadge
import com.mypayment.gh.core.designsystem.MLCountryCodeSelector
import com.mypayment.gh.core.designsystem.MLGradientBackground
import com.mypayment.gh.core.designsystem.MLIconCircle
import com.mypayment.gh.core.designsystem.MLPrimaryButton
import com.mypayment.gh.core.designsystem.MLSingleSelectBottomSheet
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.designsystem.asString
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.mvi.toUserMessage
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.app_name
import paymentapp.core.designsystem.generated.resources.app_tagline
import paymentapp.core.designsystem.generated.resources.code_sent_to
import paymentapp.core.designsystem.generated.resources.invalid_credentials
import paymentapp.core.designsystem.generated.resources.logo_description
import paymentapp.core.designsystem.generated.resources.select_country
import paymentapp.core.designsystem.generated.resources.send_verification_code
import paymentapp.core.designsystem.generated.resources.sending
import paymentapp.core.designsystem.generated.resources.sorry
import paymentapp.core.designsystem.generated.resources.success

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
                    action(
                        PhoneNumberIntent.ShowDialog(
                            message = UiText.of(Res.string.code_sent_to, effect.phoneNumber),
                            title = UiText.of(Res.string.success)
                        )
                    )

                    onNavigateToVerification(effect.phoneNumber)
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
                // Logo and Branding
                MLIconCircle(
                    size = 80.dp,
                    backgroundColor = MLinkColors.White
                ) {
                    Icon(
                        painter = MLinkIcons.Send(),
                        contentDescription = stringResource(Res.string.logo_description),
                        tint = MLinkColors.Green500,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(MLinkSpacing.Large))

                Text(
                    text = stringResource(Res.string.app_name),
                    style = MLinkTypography.Heading1.copy(color = Color.White),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.Small))

                Text(
                    text = stringResource(Res.string.app_tagline),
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
                    placeholder = state.country.example,
                    leadingIcon = {
                        MLCountryCodeSelector(
                            countryCode = state.country.isoCode,
                            dialCode = state.country.dialCode,
                            enabled = !state.loading,
                            onClick = {
                                focusManager.clearFocus()
                                action(PhoneNumberIntent.ShowCountryPicker)
                            }
                        )
                    },
                    keyboardType = KeyboardType.Phone,
                    onWhiteBackground = false,
                    enabled = !state.loading
                )

                // Error Message
                if (state.error != null && !state.showErrorDialog) {
                    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                    Text(
                        text = state.error.asString(),
                        style = MLinkTypography.BodySmall,
                        color = MLinkColors.Red500,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(MLinkSpacing.MediumLarge))

                // Send Code Button
                MLPrimaryButton(
                    text = if (state.loading) stringResource(Res.string.sending) else stringResource(Res.string.send_verification_code),
                    onClick = {
                        focusManager.clearFocus()
                        action(PhoneNumberIntent.Submit)
                    },
                    enabled = state.phoneNumber.isNotBlank() && !state.loading
                )
            }
        }
    }

    if (state.showCountryPicker) {
        MLSingleSelectBottomSheet(
            title = stringResource(Res.string.select_country),
            items = PhoneCountry.entries,
            selectedId = state.country.id,
            onItemSelected = { action(PhoneNumberIntent.CountrySelected(it)) },
            onDismiss = { action(PhoneNumberIntent.HideCountryPicker) },
            leading = { FlagBadge(countryCode = it.isoCode, size = 32.dp) }
        )
    }

    ErrorDialog(
        showDialog = state.showErrorDialog,
        title = state.title?.asString() ?: stringResource(Res.string.sorry),
        message = state.error?.asString() ?: stringResource(Res.string.invalid_credentials),
        onDismiss = { action(PhoneNumberIntent.HideDialog) }
    )

    ErrorDialogHost(events = commonEffect) { it.toUserMessage() }
}
