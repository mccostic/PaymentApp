package org.mypayment.gh.feature.account.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.mvi.util.AppConstants.FIFTEEN
import com.mypayment.gh.core.mvi.util.AppConstants.TEN
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase

class AddAccountViewModel(
    private val addAccountUseCase: AddAccountUseCase
) : MviViewModel<AddAccountIntent, AddAccountState, AddAccountEffect>(
    initialState = AddAccountState()
) {

    private val mobileMoneyProviders = listOf(
        Provider("mtn", "MTN Mobile Money", com.mypayment.gh.core.designsystem.MLinkColors.Yellow500),
        Provider("telecel", "Telecel Cash", com.mypayment.gh.core.designsystem.MLinkColors.Red500),
        Provider("airteltigo", "AirtelTigo Money", com.mypayment.gh.core.designsystem.MLinkColors.Red600)
    )

    private val banks = listOf(
        Provider("zenith", "Zenith Bank", com.mypayment.gh.core.designsystem.MLinkColors.Red600),
        Provider("gcb", "GCB Bank", com.mypayment.gh.core.designsystem.MLinkColors.Green600),
        Provider("cal", "CAL Bank", com.mypayment.gh.core.designsystem.MLinkColors.Blue600),
        Provider("stanbic", "Stanbic Bank", com.mypayment.gh.core.designsystem.MLinkColors.Blue800),
        Provider("fidelity", "Fidelity Bank", com.mypayment.gh.core.designsystem.MLinkColors.Green700),
        Provider("ecobank", "Ecobank Ghana", com.mypayment.gh.core.designsystem.MLinkColors.Blue700)
    )

    override suspend fun handleIntent(intent: AddAccountIntent) {
        when (intent) {
            is AddAccountIntent.SelectAccountType -> {
                val providers = if (intent.type == AccountTypeSelection.BANK) banks else mobileMoneyProviders
                setState {
                    copy(
                        accountType = intent.type,
                        providers = providers,
                        showProviderSheet = true,
                        error = null
                    )
                }
            }

            is AddAccountIntent.SelectProvider -> {
                setState {
                    copy(
                        selectedProvider = intent.provider,
                        showProviderSheet = false,
                        error = null
                    )
                }
            }

            is AddAccountIntent.UpdateAccountNumber -> {
                val filtered = intent.number.filter { it.isDigit() }.take(FIFTEEN)
                setState { copy(accountNumber = filtered, error = null) }
            }

            AddAccountIntent.ShowProviderSheet -> {
                val providers = if (state.value.accountType == AccountTypeSelection.BANK) banks else mobileMoneyProviders
                setState { copy(showProviderSheet = true, providers = providers) }
            }

            AddAccountIntent.HideProviderSheet -> {
                setState { copy(showProviderSheet = false) }
                if (state.value.selectedProvider == null && state.value.accountType != AccountTypeSelection.NONE) {
                    setState { copy(accountType = AccountTypeSelection.NONE) }
                }
            }

            AddAccountIntent.ShowAccountTypeSheet -> {
                setState { copy(showAccountTypeSheet = true) }
            }

            AddAccountIntent.HideAccountTypeSheet -> {
                setState { copy(showAccountTypeSheet = false) }
            }

            AddAccountIntent.SubmitAccount -> submitAccount()

            AddAccountIntent.ClearAndGoBack -> {
                setState {
                    copy(
                        accountType = AccountTypeSelection.NONE,
                        selectedProvider = null,
                        accountNumber = "",
                        error = null
                    )
                }
            }
        }
    }

    private fun submitAccount() {
        val currentState = state.value

        // Validation
        if (currentState.selectedProvider == null) {
            setState { copy(error = "Please select a provider") }
            return
        }

        if (currentState.accountNumber.length < TEN) {
            setState { copy(error = "Account number must be at least 10 digits") }
            return
        }

        setState { copy(loading = true, error = null) }

        // Convert AccountTypeSelection to domain AccountType
        val domainAccountType = when (currentState.accountType) {
            AccountTypeSelection.BANK -> AccountType.BANK
            AccountTypeSelection.MOBILE_MONEY -> AccountType.MOBILE_MONEY
            AccountTypeSelection.NONE -> {
                setState { copy(loading = false, error = "Invalid account type") }
                return
            }
        }

        // Call use case
        launchApi(
            call = {
                addAccountUseCase(
                    accountType = domainAccountType,
                    providerId = currentState.selectedProvider.id,
                    accountNumber = currentState.accountNumber
                )
            },
            onSuccess = { account ->
                setState { copy(loading = false) }
                postEffect(AddAccountEffect.ShowSuccess("Account added successfully"))
                postEffect(AddAccountEffect.AccountAdded(account))
                postEffect(AddAccountEffect.NavigateBack)
            }
        ).invokeOnCompletion {
            setState { copy(loading = false) }
        }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, error = e.message ?: "Failed to add account") }
        postEffect(AddAccountEffect.ShowError(e.message ?: "Failed to add account"))
    }
}
