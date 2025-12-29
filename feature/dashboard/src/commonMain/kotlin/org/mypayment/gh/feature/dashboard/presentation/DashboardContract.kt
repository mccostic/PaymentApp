package org.mypayment.gh.feature.dashboard.presentation

import org.mypayment.gh.feature.account.domain.model.Account

sealed interface DashboardEffect {
    data class NavigateToShare(val requestId: String) : DashboardEffect
    object NavigateToAddAccount : DashboardEffect
    data class ShowSuccess(val message: String) : DashboardEffect
}

sealed interface DashboardIntent {
    data class SelectTab(val tab: Int) : DashboardIntent
    data class SelectAccount(val accountId: Long?) : DashboardIntent
    data class UpdateAmount(val amount: String) : DashboardIntent
    data class UpdateDescription(val description: String) : DashboardIntent
    data class ToggleAllowPayerAmount(val allow: Boolean) : DashboardIntent
    object CreatePaymentRequest : DashboardIntent
    object NavigateToAddAccount : DashboardIntent
    data class LoadTransactions(val refresh: Boolean = false) : DashboardIntent
    data class OnAccountAdded(val account: Account) : DashboardIntent // NEW
}

// State
data class DashboardState(
    val selectedTab: Int = 0,
    val accounts: List<PaymentAccount> = emptyList(),
    val selectedAccount: PaymentAccount? = null,
    val amount: String = "",
    val description: String = "",
    val allowPayerAmount: Boolean = false,
    val transactions: List<Transaction> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val createdRequestId: String? = null
)

data class PaymentAccount(
    val id: Long,
    val number: String,
    val type: AccountType,
    val providerName: String,
    val displayName: String
)

enum class AccountType {
    BANK, MOBILE_MONEY
}

data class Transaction(
    val id: Long,
    val amount: String,
    val description: String,
    val status: TransactionStatus,
    val date: Long,
    val accountName: String
)

enum class TransactionStatus {
    PENDING, PAID, CANCELLED
}
