package org.mypayment.gh.feature.request.presentation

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
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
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
                    MLHorizontalDivider()
                    MLGreenButton(
                        text = if (state.loading) "Creating..." else "Create request",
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
                            error = state.error,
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
                    title = "Couldn't load your accounts",
                    message = "Check your connection and try again.",
                    buttonText = "Try again",
                    onButtonClick = { action(CreateRequestIntent.RetryLoadAccounts) },
                    modifier = modifier.fillMaxSize().padding(paddingValues).padding(MLinkSpacing.Large)
                )
            }

            state.inactiveAccounts.isNotEmpty() -> {
                AccountsPlaceholder(
                    title = "Your accounts are deactivated",
                    message = "Reactivate an account to create a payment request.",
                    buttonText = "Reactivate an account",
                    onButtonClick = onShowMoreAccounts,
                    modifier = modifier.fillMaxSize().padding(paddingValues).padding(MLinkSpacing.Large)
                )
            }

            else -> {
                AccountsPlaceholder(
                    title = "No accounts added yet",
                    message = "Add an account to receive money, then you can create a payment request.",
                    buttonText = "Add account",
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
