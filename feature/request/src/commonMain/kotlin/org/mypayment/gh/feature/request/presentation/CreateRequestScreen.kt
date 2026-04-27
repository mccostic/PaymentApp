package org.mypayment.gh.feature.request.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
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
                    eff.token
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


    Scaffold (floatingActionButton = {
        FloatingActionButton(
            onClick = { action(CreateRequestIntent.NavigateToAddAccount) },
            containerColor = MLinkColors.Green500,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                painter = MLinkIcons.Plus(),
                contentDescription = "Add account"
            )
        }
    }){
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(MLinkSpacing.Medium)
        ) {
            item {
                PaymentDetailsCard(
                    accounts = state.accounts,
                    selectedAccount = state.selectedAccount,
                    amount = state.amount,
                    description = state.description,
                    allowPayerAmount = state.allowPayerAmount,
                    loading = state.loading,
                    isLoadingAccounts = state.isLoadingAccounts,
                    error = state.error,
                    onSelectAccount = { action(CreateRequestIntent.SelectAccount(it?.id)) },
                    onAmountChange = { action(CreateRequestIntent.UpdateAmount(it)) },
                    onDescriptionChange = { action(CreateRequestIntent.UpdateDescription(it)) },
                    onTogglePayerAmount = { action(CreateRequestIntent.ToggleAllowPayerAmount(it)) },
                    onCreateRequest = { action(CreateRequestIntent.CreatePaymentRequest) }
                )
            }
        }
    }
}
