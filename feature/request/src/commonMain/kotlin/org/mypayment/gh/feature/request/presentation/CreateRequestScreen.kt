package org.mypayment.gh.feature.request.presentation

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.accounts_deactivated_message
import paymentapp.core.designsystem.generated.resources.accounts_deactivated_title
import paymentapp.core.designsystem.generated.resources.accounts_load_failed_message
import paymentapp.core.designsystem.generated.resources.accounts_load_failed_title
import paymentapp.core.designsystem.generated.resources.add_account
import paymentapp.core.designsystem.generated.resources.add_account_to_receive
import paymentapp.core.designsystem.generated.resources.create_request
import paymentapp.core.designsystem.generated.resources.creating
import paymentapp.core.designsystem.generated.resources.no_accounts_added
import paymentapp.core.designsystem.generated.resources.reactivate_an_account
import paymentapp.core.designsystem.generated.resources.try_again
import org.jetbrains.compose.resources.stringResource
import com.mypayment.gh.core.designsystem.asString
import androidx.compose.foundation.background
import com.mypayment.gh.core.designsystem.MLinkIcons
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import org.mypayment.gh.feature.request.presentation.components.AccountsPlaceholder
import com.mypayment.gh.core.designsystem.MLinkColors
import androidx.compose.ui.Alignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.mypayment.gh.core.designsystem.MLGreenButton
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow
import org.mypayment.gh.feature.request.presentation.components.PaymentDetailsCard
import com.mypayment.gh.core.designsystem.ErrorDialogHost
import com.mypayment.gh.core.mvi.toUserMessage

@Composable
fun CreateRequestScreen(
    state: CreateRequestState,
    effect: Flow<CreateRequestEffect>,
    commonEffect: Flow<CommonEffect>,
    action: (CreateRequestIntent) -> Unit,
    onNavigateToAddAccount: () -> Unit,
    onNavigateToShare: (String, String, Boolean, String, Long, String, String, String) -> Unit,
    onShowMoreAccounts: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        effect.collect { eff ->
            when (eff) {
                is CreateRequestEffect.NavigateToShare -> onNavigateToShare(
                    eff.requestId,
                    eff.amount,
                    eff.allowPayerAmount,
                    eff.description,
                    eff.accountId,
                    eff.paymentLink,
                    eff.token,
                    eff.currency
                )
                CreateRequestEffect.NavigateToAddAccount -> onNavigateToAddAccount()
                is CreateRequestEffect.ShowSuccess -> {}
                is CreateRequestEffect.ShowError -> {}
            }
        }
    }

    val isButtonEnabled = !state.loading && state.selectedAccount != null &&
        state.description.isNotBlank() && (state.allowPayerAmount || state.amount.isNotBlank())

    val hasAccounts = state.accounts.isNotEmpty()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (hasAccounts) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    MLGreenButton(
                        text = if (state.loading) stringResource(Res.string.creating) else stringResource(Res.string.create_request),
                        onClick = { action(CreateRequestIntent.CreatePaymentRequest) },
                        enabled = isButtonEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium)
                    )
                }
            }
        }
    ) { paddingValues ->
        when {
            hasAccounts -> {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = MLinkSpacing.Medium,
                        end = MLinkSpacing.Medium,
                        top = paddingValues.calculateTopPadding() + MLinkSpacing.Small,
                        bottom = paddingValues.calculateBottomPadding() + MLinkSpacing.Medium
                    )
                ) {
                    item {
                        PaymentDetailsCard(
                            accounts = state.accounts,
                            selectedAccount = state.selectedAccount,
                            amount = state.amount,
                            description = state.description,
                            allowPayerAmount = state.allowPayerAmount,
                            error = state.error?.asString(),
                            onSelectAccount = { action(CreateRequestIntent.SelectAccount(it?.id)) },
                            onAmountChange = { action(CreateRequestIntent.UpdateAmount(it)) },
                            onDescriptionChange = { action(CreateRequestIntent.UpdateDescription(it)) },
                            onTogglePayerAmount = { action(CreateRequestIntent.ToggleAllowPayerAmount(it)) },
                            onShowMoreAccounts = onShowMoreAccounts
                        )
                    }
                }
            }

            state.isLoadingAccounts -> {
                Box(
                    modifier = modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MLinkColors.Green500)
                }
            }

            state.accountsLoadFailed -> {
                AccountsPlaceholder(
                    title = stringResource(Res.string.accounts_load_failed_title),
                    message = stringResource(Res.string.accounts_load_failed_message),
                    buttonText = stringResource(Res.string.try_again),
                    onButtonClick = { action(CreateRequestIntent.RetryLoadAccounts) },
                    modifier = modifier.fillMaxSize().padding(paddingValues).padding(MLinkSpacing.Large)
                )
            }

            state.inactiveAccounts.isNotEmpty() -> {
                AccountsPlaceholder(
                    title = stringResource(Res.string.accounts_deactivated_title),
                    message = stringResource(Res.string.accounts_deactivated_message),
                    buttonText = stringResource(Res.string.reactivate_an_account),
                    onButtonClick = onShowMoreAccounts,
                    modifier = modifier.fillMaxSize().padding(paddingValues).padding(MLinkSpacing.Large)
                )
            }

            else -> {
                AccountsPlaceholder(
                    title = stringResource(Res.string.no_accounts_added),
                    message = stringResource(Res.string.add_account_to_receive),
                    buttonText = stringResource(Res.string.add_account),
                    onButtonClick = onNavigateToAddAccount,
                    buttonIcon = {
                        Icon(
                            painter = MLinkIcons.Plus(),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = modifier.fillMaxSize().padding(paddingValues).padding(MLinkSpacing.Large)
                )
            }
        }
    }

    ErrorDialogHost(events = commonEffect) { it.toUserMessage() }
}
