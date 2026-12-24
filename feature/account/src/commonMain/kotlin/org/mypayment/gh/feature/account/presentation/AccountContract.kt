package org.mypayment.gh.feature.account.presentation

import com.mypayment.gh.core.designsystem.UiText
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.Provider

sealed interface AddAccountIntent {
    data class SelectAccountType(val type: AccountTypeSelection) : AddAccountIntent
    data class SelectProvider(val provider: Provider) : AddAccountIntent
    data class UpdateAccountNumber(val number: String) : AddAccountIntent
    data class UpdateAccountHolderName(val name: String) : AddAccountIntent
    object ShowProviderSheet : AddAccountIntent
    object HideProviderSheet : AddAccountIntent
    object ShowAccountTypeSheet : AddAccountIntent
    object HideAccountTypeSheet : AddAccountIntent
    object SubmitAccount : AddAccountIntent
    object ClearAndGoBack : AddAccountIntent
}

data class AddAccountState(
    val accountType: AccountTypeSelection = AccountTypeSelection.NONE,
    val selectedProvider: Provider? = null,
    val accountNumber: String = "",
    val accountHolderName: String = "",
    val showProviderSheet: Boolean = false,
    val showAccountTypeSheet: Boolean = false,
    val loading: Boolean = false,
    val providersLoading: Boolean = false,
    val error: UiText? = null,
    val providers: List<Provider> = emptyList()
)

enum class AccountTypeSelection {
    NONE, BANK, MOBILE_MONEY
}

sealed interface AddAccountEffect {
    object NavigateBack : AddAccountEffect
    data class ShowError(val message: UiText) : AddAccountEffect
    data class ShowSuccess(val message: UiText) : AddAccountEffect
    data class AccountAdded(val account: Account) : AddAccountEffect
}
