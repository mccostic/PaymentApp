package org.mypayment.gh.feature.request.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLGreenButton
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow
import org.mypayment.gh.feature.request.presentation.components.PaymentDetailsCard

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

    LaunchedEffect(Unit) {
        commonEffect.collect { eff ->
            when (eff) {
                is CommonEffect.Toast -> println("Toast: ${eff.message}")
                else -> {}
            }
        }
    }

    val isButtonEnabled = !state.loading && state.selectedAccount != null &&
        state.description.isNotBlank() && (state.allowPayerAmount || state.amount.isNotBlank())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                tonalElevation = 0.dp
            ) {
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
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = MLinkSpacing.Medium,
                end = MLinkSpacing.Medium,
                bottom = MLinkSpacing.Medium,
                top = MLinkSpacing.Small)
        ) {
            item {
                PaymentDetailsCard(
                    accounts = state.accounts,
                    selectedAccount = state.selectedAccount,
                    amount = state.amount,
                    description = state.description,
                    allowPayerAmount = state.allowPayerAmount,
                    isLoadingAccounts = state.isLoadingAccounts,
                    error = state.error,
                    onSelectAccount = { action(CreateRequestIntent.SelectAccount(it?.id)) },
                    onAmountChange = { action(CreateRequestIntent.UpdateAmount(it)) },
                    onDescriptionChange = { action(CreateRequestIntent.UpdateDescription(it)) },
                    onTogglePayerAmount = { action(CreateRequestIntent.ToggleAllowPayerAmount(it)) },
                    onAddAccount = onNavigateToAddAccount,
                    onShowMoreAccounts = onShowMoreAccounts
                )
            }
        }
    }
}
