package org.mypayment.gh.feature.account.presentation

import androidx.compose.ui.graphics.Color
import org.mypayment.gh.feature.account.domain.model.Account

// Intent - User Actions
sealed interface AddAccountIntent {
    data class SelectAccountType(val type: AccountTypeSelection) : AddAccountIntent
    data class SelectProvider(val provider: Provider) : AddAccountIntent
    data class UpdateAccountNumber(val number: String) : AddAccountIntent
    object ShowProviderSheet : AddAccountIntent
    object HideProviderSheet : AddAccountIntent
    object ShowAccountTypeSheet : AddAccountIntent
    object HideAccountTypeSheet : AddAccountIntent
    object SubmitAccount : AddAccountIntent
    object ClearAndGoBack : AddAccountIntent
}

// State - UI State
data class AddAccountState(
    val accountType: AccountTypeSelection = AccountTypeSelection.NONE,
    val selectedProvider: Provider? = null,
    val accountNumber: String = "",
    val showProviderSheet: Boolean = false,
    val showAccountTypeSheet: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val providers: List<Provider> = emptyList()
)

data class Provider(
    val id: String,
    val name: String,
    val color: Color
)

enum class AccountTypeSelection {
    NONE, BANK, MOBILE_MONEY
}

// Effect - One-time Events

sealed interface AddAccountEffect {
    object NavigateBack : AddAccountEffect
    data class ShowError(val message: String) : AddAccountEffect
    data class ShowSuccess(val message: String) : AddAccountEffect
    data class AccountAdded(val account: Account) : AddAccountEffect
}
