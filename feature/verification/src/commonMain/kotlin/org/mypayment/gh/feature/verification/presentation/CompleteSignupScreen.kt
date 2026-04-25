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
import com.mypayment.gh.core.designsystem.MLGradientBackground
import com.mypayment.gh.core.designsystem.MLPrimaryButton
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow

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
            ) { focusManager.clearFocus() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.Large),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Complete Your Profile",
                    style = MLinkTypography.Heading1,
                    color = MLinkColors.White
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Tell us your name to get started",
                    style = MLinkTypography.Body,
                    color = MLinkColors.White.copy(alpha = 0.8f)
                )

                Spacer(Modifier.height(MLinkSpacing.XLarge))

                MLTextField(
                    value = state.firstName,
                    onValueChange = { action(CompleteSignupIntent.FirstNameChanged(it)) },
                    label = "First Name",
                    placeholder = "Enter your first name",
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                    isError = state.error != null && state.firstName.isBlank()
                )

                Spacer(Modifier.height(MLinkSpacing.Medium))

                MLTextField(
                    value = state.lastName,
                    onValueChange = { action(CompleteSignupIntent.LastNameChanged(it)) },
                    label = "Last Name",
                    placeholder = "Enter your last name",
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                    isError = state.error != null && state.lastName.isBlank()
                )

                state.error?.let { error ->
                    Spacer(Modifier.height(MLinkSpacing.Small))
                    Text(text = error, style = MLinkTypography.BodySmall, color = MLinkColors.Red500)
                }

                Spacer(Modifier.height(MLinkSpacing.XLarge))

                MLPrimaryButton(
                    text = "Create Account",
                    onClick = { action(CompleteSignupIntent.Submit) },
                    isLoading = state.loading,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
