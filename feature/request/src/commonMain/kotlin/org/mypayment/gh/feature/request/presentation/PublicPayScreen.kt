package org.mypayment.gh.feature.request.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.mypayment.gh.core.designsystem.util.currencySymbol
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.mvi.toUserMessage
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.amount_with_currency
import paymentapp.core.designsystem.generated.resources.error
import paymentapp.core.designsystem.generated.resources.paid_via
import paymentapp.core.designsystem.generated.resources.pay_now
import paymentapp.core.designsystem.generated.resources.payer_phone_hint
import paymentapp.core.designsystem.generated.resources.payment_initiated_body
import paymentapp.core.designsystem.generated.resources.payment_initiated_title
import paymentapp.core.designsystem.generated.resources.payment_request_title

@Composable
fun PublicPayScreen(
    state: PublicPayState,
    effect: Flow<PublicPayEffect>,
    commonEffect: Flow<CommonEffect>,
    action: (PublicPayIntent) -> Unit = {},
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        effect.collect {
            when (it) {
                is PublicPayEffect.ShowSuccess -> { /* handled via state.success */ }
                PublicPayEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    MLGradientBackground {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                state.loading -> CircularProgressIndicator(color = MLinkColors.White)

                state.success -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(MLinkSpacing.Large),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(Res.string.payment_initiated_title), style = MLinkTypography.Heading1, color = MLinkColors.White)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = state.successMessage?.asString() ?: stringResource(Res.string.payment_initiated_body),
                            style = MLinkTypography.Body,
                            color = MLinkColors.White.copy(alpha = 0.8f)
                        )
                    }
                }

                state.details != null -> {
                    val details = state.details
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(MLinkSpacing.Large),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(Res.string.payment_request_title), style = MLinkTypography.Heading1, color = MLinkColors.White)

                        Spacer(Modifier.height(MLinkSpacing.Medium))

                        details.description?.let {
                            Text(it, style = MLinkTypography.Body, color = MLinkColors.White.copy(alpha = 0.9f))
                            Spacer(Modifier.height(MLinkSpacing.Small))
                        }

                        if (!details.payerSetsAmount && details.amount != null) {
                            Text(
                                "${currencySymbol(details.currency)}${details.amount}",
                                style = MLinkTypography.Heading1,
                                color = MLinkColors.White
                            )
                        }

                        details.providerName?.let {
                            Spacer(Modifier.height(MLinkSpacing.Small))
                            Text(
                                stringResource(Res.string.paid_via, it),
                                style = MLinkTypography.BodySmall,
                                color = MLinkColors.White.copy(alpha = 0.7f)
                            )
                        }

                        Spacer(Modifier.height(MLinkSpacing.XLarge))

                        MLTextField(
                            value = state.payerPhone,
                            onValueChange = { action(PublicPayIntent.UpdatePayerPhone(it)) },
                            placeholder = stringResource(Res.string.payer_phone_hint),
                            keyboardType = KeyboardType.Phone,
                            imeAction = if (details.payerSetsAmount) ImeAction.Next else ImeAction.Done
                        )

                        if (details.payerSetsAmount) {
                            Spacer(Modifier.height(MLinkSpacing.Medium))
                            MLTextField(
                                value = state.amount,
                                onValueChange = { action(PublicPayIntent.UpdateAmount(it)) },
                                placeholder = stringResource(Res.string.amount_with_currency, currencySymbol(details.currency)),
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            )
                        }

                        state.error?.let {
                            Spacer(Modifier.height(MLinkSpacing.Small))
                            Text(it.asString(), style = MLinkTypography.BodySmall, color = MLinkColors.Red500)
                        }

                        Spacer(Modifier.height(MLinkSpacing.XLarge))

                        MLPrimaryButton(
                            text = stringResource(Res.string.pay_now),
                            onClick = { action(PublicPayIntent.InitiatePayment) },
                            enabled = !state.initiating,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                state.error != null -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(MLinkSpacing.Large),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(Res.string.error), style = MLinkTypography.Heading1, color = MLinkColors.White)
                        Spacer(Modifier.height(8.dp))
                        Text(state.error.asString(), style = MLinkTypography.Body, color = MLinkColors.White.copy(alpha = 0.8f))
                    }
                }

                else -> { /* idle */ }
            }
        }
    }

    ErrorDialogHost(events = commonEffect) { it.toUserMessage() }
}
