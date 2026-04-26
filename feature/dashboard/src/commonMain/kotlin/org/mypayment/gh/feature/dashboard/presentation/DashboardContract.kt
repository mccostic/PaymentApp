package org.mypayment.gh.feature.dashboard.presentation

import com.mypayment.gh.core.designsystem.ThemePreference
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.request.domain.model.PaymentRequest

sealed interface DashboardEffect {
    data class NavigateToShare(val request: PaymentRequest) : DashboardEffect
    object NavigateToAddAccount : DashboardEffect
    object NavigateToLogin : DashboardEffect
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
    object Logout : DashboardIntent
    data class LoadTransactions(val refresh: Boolean = false) : DashboardIntent
    data class LoadAccounts(val refresh: Boolean = false) : DashboardIntent
    data class AccountAdded(val account: Account) : DashboardIntent
    data class ShowAccountSheet(val account: Account) : DashboardIntent
    object HideAccountSheet : DashboardIntent
    data class UpdateEditLabel(val label: String) : DashboardIntent
    data class ToggleEditDefault(val isDefault: Boolean) : DashboardIntent
    object SaveAccountChanges : DashboardIntent
    data class RequestPaymentForAccount(val accountId: Long) : DashboardIntent
    object ClearPendingAccount : DashboardIntent
    data class SetTheme(val pref: ThemePreference) : DashboardIntent
}

data class DashboardState(
    val selectedTab: Int = 0,
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val amount: String = "",
    val description: String = "",
    val allowPayerAmount: Boolean = false,
    val transactions: List<Transaction> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val createdRequestId: String? = null,
    val isRefreshingHistory: Boolean = false,
    val isRefreshingAccounts: Boolean = false,
    val userPhone: String? = null,
    val userFirstName: String? = null,
    val userLastName: String? = null,
    val editingAccount: Account? = null,
    val editLabel: String = "",
    val editIsDefault: Boolean = false,
    val isUpdatingAccount: Boolean = false,
    val updateError: String? = null,
    val pendingRequestAccountId: Long? = null,
    val themePreference: ThemePreference = ThemePreference.SYSTEM
)

data class Transaction(
    val id: Long,
    val amount: String,
    val description: String,
    val status: TransactionStatus,
    val date: Long,
    val accountName: String,
    val allowPayerAmount: Boolean = false,
    val currency: String
)

enum class TransactionStatus {
    PENDING, PAID, CANCELLED, EXPIRED
}
