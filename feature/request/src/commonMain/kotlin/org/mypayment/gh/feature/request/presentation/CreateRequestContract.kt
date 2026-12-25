package org.mypayment.gh.feature.request.presentation

import com.mypayment.gh.core.designsystem.UiText
import org.mypayment.gh.feature.account.domain.model.Account

sealed interface CreateRequestIntent {
    data class SelectAccount(val accountId: Long?) : CreateRequestIntent
    data class UpdateAmount(val amount: String) : CreateRequestIntent
    data class UpdateDescription(val description: String) : CreateRequestIntent
    data class ToggleAllowPayerAmount(val allow: Boolean) : CreateRequestIntent
    object CreatePaymentRequest : CreateRequestIntent
    object NavigateToAddAccount : CreateRequestIntent
    object RetryLoadAccounts : CreateRequestIntent
    data class OnAccountAdded(val account: Account) : CreateRequestIntent
}

data class CreateRequestState(
    /** Active accounts only: the ones that can receive money. */
    val accounts: List<Account> = emptyList(),
    val inactiveAccounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val amount: String = "",
    val description: String = "",
    val currency: String? = null,
    val allowPayerAmount: Boolean = false,
    val loading: Boolean = false,
    val isLoadingAccounts: Boolean = true,
    val accountsLoadFailed: Boolean = false,
    val error: UiText? = null
)

sealed interface CreateRequestEffect {
    data class NavigateToShare(
        val requestId: String,
        val amount: String,
        val allowPayerAmount: Boolean,
        val description: String,
        val accountId: Long,
        val paymentLink: String,
        val token: String,
        val currency: String
    ) : CreateRequestEffect
    object NavigateToAddAccount : CreateRequestEffect
    data class ShowSuccess(val message: UiText) : CreateRequestEffect
    data class ShowError(val message: UiText) : CreateRequestEffect
}
