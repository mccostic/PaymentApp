package org.mypayment.gh.feature.account.presentation

import com.mypayment.gh.core.designsystem.UiText
import org.mypayment.gh.feature.account.domain.model.Account

sealed interface AccountsIntent {
    data class LoadAccounts(val refresh: Boolean = false) : AccountsIntent
    object LoadMore : AccountsIntent
    data class ShowAccountSheet(val account: Account) : AccountsIntent
    object HideAccountSheet : AccountsIntent
    data class UpdateEditLabel(val label: String) : AccountsIntent
    data class ToggleEditDefault(val isDefault: Boolean) : AccountsIntent
    object SaveAccountChanges : AccountsIntent
    data class AskToDeactivate(val account: Account) : AccountsIntent
    object CancelDeactivate : AccountsIntent
    object ConfirmDeactivate : AccountsIntent
    object CancelReactivate : AccountsIntent
    object ConfirmReactivate : AccountsIntent
    object NavigateToAddAccount : AccountsIntent
    data class RequestPaymentForAccount(val accountId: Long) : AccountsIntent
    data class AccountAdded(val account: Account) : AccountsIntent
}

sealed interface AccountsEffect {
    object NavigateToAddAccount : AccountsEffect
    data class RequestPaymentForAccount(val accountId: Long) : AccountsEffect
}

data class AccountsState(
    val accounts: List<Account> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val hasNextPage: Boolean = false,
    val editingAccount: Account? = null,
    val editLabel: String = "",
    val editIsDefault: Boolean = false,
    val isUpdatingAccount: Boolean = false,
    val updateError: UiText? = null,
    val accountToDeactivate: Account? = null,
    val accountToReactivate: Account? = null,
    /** The account being deactivated or reactivated. */
    val busyAccountId: Long? = null
) {
    val isLabelChanged: Boolean
        get() = editingAccount != null && editLabel.trim() != editingAccount.accountLabel.orEmpty()

    val isDefaultChanged: Boolean
        get() = editingAccount != null && editIsDefault != editingAccount.isDefault

    val hasChanges: Boolean get() = isLabelChanged || isDefaultChanged
}
