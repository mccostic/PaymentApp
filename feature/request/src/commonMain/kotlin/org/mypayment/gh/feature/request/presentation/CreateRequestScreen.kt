package org.mypayment.gh.feature.request.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow
import org.mypayment.gh.feature.request.presentation.components.AccountSelectionCard
import org.mypayment.gh.feature.request.presentation.components.EmptyStateCard
import org.mypayment.gh.feature.request.presentation.components.PaymentDetailsCard

@Composable
fun CreateRequestScreen(
    state: CreateRequestState,
    effect: Flow<CreateRequestEffect>,
    commonEffect: Flow<CommonEffect>,
    action: (CreateRequestIntent) -> Unit,
    onNavigateToAddAccount: () -> Unit,
    onNavigateToShare: (String, String, Boolean, String, Long, String, String) -> Unit,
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
                    eff.token)
                CreateRequestEffect.NavigateToAddAccount -> onNavigateToAddAccount()
                is CreateRequestEffect.ShowSuccess -> {}
                is CreateRequestEffect.ShowError -> {}
            }
        }
    }

    LaunchedEffect(Unit) {
        commonEffect.collect { effect ->
            when (effect) {
                is CommonEffect.Toast -> println("Toast: ${effect.message}")
                else -> {}
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(MLinkSpacing.Medium)
    ) {
        if (state.selectedAccount != null) {
            item {
                PaymentDetailsCard(
                    amount = state.amount,
                    description = state.description,
                    allowPayerAmount = state.allowPayerAmount,
                    selectedAccount = state.selectedAccount,
                    loading = state.loading,
                    error = state.error,
                    onAmountChange = { action(CreateRequestIntent.UpdateAmount(it)) },
                    onDescriptionChange = { action(CreateRequestIntent.UpdateDescription(it)) },
                    onTogglePayerAmount = { action(CreateRequestIntent.ToggleAllowPayerAmount(it)) },
                    onCreateRequest = { action(CreateRequestIntent.CreatePaymentRequest) }
                )
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
            }
        } else if (state.accounts.isNotEmpty()) {
            item {
                EmptyStateCard(
                    icon = MLinkIcons.CreditCard(),
                    title = "Select an account below",
                    subtitle = "Choose where you want to receive the money"
                )
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
            }
        }

        item {
            AccountSelectionCard(
                accounts = state.accounts,
                selectedAccount = state.selectedAccount,
                onSelectAccount = { action(CreateRequestIntent.SelectAccount(it?.id)) },
                onAddAccount = { action(CreateRequestIntent.NavigateToAddAccount) }
            )
        }
    }
}

