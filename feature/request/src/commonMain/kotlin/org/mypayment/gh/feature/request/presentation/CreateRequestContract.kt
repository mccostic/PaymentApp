package org.mypayment.gh.feature.request.presentation

import org.mypayment.gh.feature.account.domain.model.Account

// Intent - User Actions
sealed interface CreateRequestIntent {
    data class SelectAccount(val accountId: Long?) : CreateRequestIntent
    data class UpdateAmount(val amount: String) : CreateRequestIntent
    data class UpdateDescription(val description: String) : CreateRequestIntent
    data class ToggleAllowPayerAmount(val allow: Boolean) : CreateRequestIntent
    object CreatePaymentRequest : CreateRequestIntent
    object NavigateToAddAccount : CreateRequestIntent
    data class OnAccountAdded(val account: Account) : CreateRequestIntent // NEW
}

// State - UI State
data class CreateRequestState(
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val amount: String = "",
    val description: String = "",
    val allowPayerAmount: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null
)

// Effect - One-time Events
sealed interface CreateRequestEffect {
    data class NavigateToShare(val requestId: String,
                               val amount: String,
                               val allowPayerAmount: Boolean,
                               val description: String,
                               val accountId: Long,
                               val paymentLink: String) : CreateRequestEffect
    object NavigateToAddAccount : CreateRequestEffect
    data class ShowSuccess(val message: String) : CreateRequestEffect
    data class ShowError(val message: String) : CreateRequestEffect
}
