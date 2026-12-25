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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialogHost
import com.mypayment.gh.core.designsystem.MLGradientBackground
import com.mypayment.gh.core.designsystem.MLPrimaryButton
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.asString
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.mvi.toUserMessage
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.complete_profile_subtitle
import paymentapp.core.designsystem.generated.resources.complete_profile_title
import paymentapp.core.designsystem.generated.resources.create_account
import paymentapp.core.designsystem.generated.resources.first_name
import paymentapp.core.designsystem.generated.resources.last_name

@Composable
fun CompleteSignupScreen(
    state: CompleteSignupState,
    effect: Flow<CompleteSignupEffect>,
    commonEffect: Flow<CommonEffect>,
    action: (CompleteSignupIntent) -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        effect.collect {
            when (it) {
                CompleteSignupEffect.NavigateToDashboard -> onNavigateToDashboard()
            }
        }
    }

    MLGradientBackground {
        Box(
            modifier = modifier.fillMaxSize().clickable(
                interactionSource = interactionSource,
                indication = null
            ) { focusManager.clearFocus() }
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
                Text(
                    text = stringResource(Res.string.complete_profile_title),
                    style = MLinkTypography.Heading1,
                    color = MLinkColors.White
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(Res.string.complete_profile_subtitle),
                    style = MLinkTypography.Body,
                    color = MLinkColors.White.copy(alpha = 0.8f)
                )

                Spacer(Modifier.height(MLinkSpacing.XLarge))

                MLTextField(
                    value = state.firstName,
                    onValueChange = { action(CompleteSignupIntent.FirstNameChanged(it)) },
                    placeholder = stringResource(Res.string.first_name),
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )

                Spacer(Modifier.height(MLinkSpacing.Medium))

                MLTextField(
                    value = state.lastName,
                    onValueChange = { action(CompleteSignupIntent.LastNameChanged(it)) },
                    placeholder = stringResource(Res.string.last_name),
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )

                state.error?.let { error ->
                    Spacer(Modifier.height(MLinkSpacing.Small))
                    Text(text = error.asString(), style = MLinkTypography.BodySmall, color = MLinkColors.Red500)
                }

                Spacer(Modifier.height(MLinkSpacing.XLarge))

                MLPrimaryButton(
                    text = stringResource(Res.string.create_account),
                    onClick = { action(CompleteSignupIntent.Submit) },
                    enabled = !state.loading,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    ErrorDialogHost(events = commonEffect) { it.toUserMessage() }
}
