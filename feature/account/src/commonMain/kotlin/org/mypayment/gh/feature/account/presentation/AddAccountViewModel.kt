package org.mypayment.gh.feature.account.presentation

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.account_added
import paymentapp.core.designsystem.generated.resources.account_number_too_short
import paymentapp.core.designsystem.generated.resources.add_account_failed
import paymentapp.core.designsystem.generated.resources.provider_required
import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.mvi.util.AppConstants.TEN
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.model.ProviderType
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase
import org.mypayment.gh.feature.account.domain.usecase.GetProvidersUseCase

class AddAccountViewModel(
    private val addAccountUseCase: AddAccountUseCase,
    private val getProvidersUseCase: GetProvidersUseCase
) : MviViewModel<AddAccountIntent, AddAccountState, AddAccountEffect>(
    initialState = AddAccountState()
) {

    override suspend fun handleIntent(intent: AddAccountIntent) {
        when (intent) {
            is AddAccountIntent.SelectAccountType -> {
                val type = if (intent.type == AccountTypeSelection.BANK) ProviderType.BANK else ProviderType.MOBILE_MONEY
                loadProviders(intent.type, type)
            }

            is AddAccountIntent.SelectProvider -> {
                setState { copy(selectedProvider = intent.provider, showProviderSheet = false, error = null) }
            }

            is AddAccountIntent.UpdateAccountNumber -> {
                val filtered = intent.number.filter { it.isDigit() }.take(20)
                setState { copy(accountNumber = filtered, error = null) }
            }

            is AddAccountIntent.UpdateAccountHolderName -> {
                setState { copy(accountHolderName = intent.name, error = null) }
            }

            AddAccountIntent.ShowProviderSheet -> {
                setState { copy(showProviderSheet = true) }
            }

            AddAccountIntent.HideProviderSheet -> {
                setState { copy(showProviderSheet = false) }
                if (state.value.selectedProvider == null && state.value.accountType != AccountTypeSelection.NONE) {
                    setState { copy(accountType = AccountTypeSelection.NONE) }
                }
            }

            AddAccountIntent.ShowAccountTypeSheet -> setState { copy(showAccountTypeSheet = true) }
            AddAccountIntent.HideAccountTypeSheet -> setState { copy(showAccountTypeSheet = false) }

            AddAccountIntent.SubmitAccount -> submitAccount()

            AddAccountIntent.ClearAndGoBack -> {
                setState { copy(accountType = AccountTypeSelection.NONE, selectedProvider = null, accountNumber = "", error = null) }
            }
        }
    }

    private fun loadProviders(typeSelection: AccountTypeSelection, providerType: ProviderType) {
        setState { copy(providersLoading = true, accountType = typeSelection, showProviderSheet = true) }
        launchApi(
            call = { getProvidersUseCase.invoke(providerType) },
            onSuccess = { providers ->
                setState { copy(providers = providers, providersLoading = false) }
            }
        ).invokeOnCompletion { setState { copy(providersLoading = false) } }
    }

    private fun submitAccount() {
        val s = state.value

        if (s.selectedProvider == null) {
            setState { copy(error = UiText.of(Res.string.provider_required)) }
            return
        }

        if (s.accountNumber.length < TEN) {
            setState { copy(error = UiText.of(Res.string.account_number_too_short)) }
            return
        }

        setState { copy(loading = true, error = null) }

        launchApi(
            call = {
                addAccountUseCase(
                    providerId = s.selectedProvider.id,
                    accountNumber = s.accountNumber,
                    accountHolderName = s.accountHolderName.ifBlank { null },
                    accountLabel = null,
                    isDefault = false,
                    providerName = s.selectedProvider.name,
                    providerType = if (s.accountType == AccountTypeSelection.BANK) AccountType.BANK else AccountType.MOBILE_MONEY,
                    providerCurrency = s.selectedProvider.currency,
                    providerCountryCode = s.selectedProvider.countryCode
                )
            },
            onSuccess = { account ->
                setState { copy(loading = false) }
                postEffect(AddAccountEffect.ShowSuccess(UiText.of(Res.string.account_added)))
                postEffect(AddAccountEffect.AccountAdded(account))
                postEffect(AddAccountEffect.NavigateBack)
            }
        ).invokeOnCompletion { setState { copy(loading = false) } }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, error = UiText.orElse(e.message, Res.string.add_account_failed)) }
        postEffect(AddAccountEffect.ShowError(UiText.orElse(e.message, Res.string.add_account_failed)))
    }
}
