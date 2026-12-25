package org.mypayment.gh.feature.request.presentation

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.account_required
import paymentapp.core.designsystem.generated.resources.amount_required
import paymentapp.core.designsystem.generated.resources.create_request_failed
import paymentapp.core.designsystem.generated.resources.error_generic
import paymentapp.core.designsystem.generated.resources.request_created
import com.mypayment.gh.core.designsystem.UiText
import org.mypayment.gh.feature.account.domain.usecase.SetAccountActiveUseCase
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.onError
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCase

class CreateRequestViewModel(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val createPaymentRequestUseCase: CreatePaymentRequestUseCase,
    private val setAccountActiveUseCase: SetAccountActiveUseCase
) : MviViewModel<CreateRequestIntent, CreateRequestState, CreateRequestEffect>(
    initialState = CreateRequestState()
) {

    init {
        loadAccounts()
        launchGuarded {
            setAccountActiveUseCase.activeChanges.collect { showAccounts(accounts = null) }
        }
    }

    override suspend fun handleIntent(intent: CreateRequestIntent) {
        when (intent) {
            is CreateRequestIntent.SelectAccount -> selectAccount(intent.accountId)
            is CreateRequestIntent.UpdateAmount -> updateAmount(intent.amount)
            is CreateRequestIntent.UpdateDescription -> updateDescription(intent.description)
            is CreateRequestIntent.ToggleAllowPayerAmount -> toggleAllowPayerAmount(intent.allow)
            CreateRequestIntent.CreatePaymentRequest -> createPaymentRequest()
            CreateRequestIntent.NavigateToAddAccount -> postEffect(CreateRequestEffect.NavigateToAddAccount)
            is CreateRequestIntent.OnAccountAdded -> onAccountAdded(intent.account)
            CreateRequestIntent.RetryLoadAccounts -> retryLoadAccounts()
        }
    }

    private fun loadAccounts() {
        launchApi(
            call = {
                getAccountsUseCase(page = 1, perPage = 10)
                    .onError { setState { copy(accountsLoadFailed = true) } }
            },
            onSuccess = { result ->
                val sorted = result.data.sortedByDescending { it.lastTransactionAt ?: "" }
                showAccounts(sorted)
                setState { copy(isLoadingAccounts = false) }
            }
        ).invokeOnCompletion { setState { copy(isLoadingAccounts = false) } }
    }

    private fun retryLoadAccounts() {
        if (state.value.isLoadingAccounts) return
        setState { copy(isLoadingAccounts = true, accountsLoadFailed = false) }
        loadAccounts()
    }

    /**
     * Splits [accounts], or the ones already loaded when null, into active and inactive,
     * taking into account what has been changed on the Accounts tab.
     */
    private fun showAccounts(accounts: List<Account>?) {
        val changes = setAccountActiveUseCase.activeChanges.value
        setState {
            val (active, inactive) = (accounts ?: (this.accounts + inactiveAccounts))
                .map { it.copy(isActive = changes[it.id] ?: it.isActive) }
                .partition { it.isActive }
            copy(
                accounts = active,
                inactiveAccounts = inactive,
                selectedAccount = selectedAccount?.takeIf { selected -> active.any { it.id == selected.id } }
            )
        }
    }

    private fun selectAccount(accountId: Long?) {
        setState { copy(selectedAccount = accounts.find { it.id == accountId }, error = null) }
    }

    private fun updateAmount(amount: String) {
        val filtered = amount.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } > 1) return
        val parts = filtered.split(".")
        if (parts.size == 2 && parts[1].length > 2) return
        setState { copy(amount = filtered, error = null) }
    }

    private fun updateDescription(description: String) {
        setState { copy(description = description, error = null) }
    }

    private fun toggleAllowPayerAmount(allow: Boolean) {
        setState { copy(allowPayerAmount = allow, amount = if (allow) "" else amount, error = null) }
    }

    private fun createPaymentRequest() {
        val s = state.value

        if (s.selectedAccount == null) {
            setState { copy(error = UiText.of(Res.string.account_required)) }
            return
        }

        if (!s.allowPayerAmount && s.amount.isBlank()) {
            setState { copy(error = UiText.of(Res.string.amount_required)) }
            return
        }

        setState { copy(loading = true, error = null) }

        launchApi(
            call = {
                createPaymentRequestUseCase(
                    payoutAccountId = s.selectedAccount.id.toInt(),
                    amount = s.amount.ifBlank { null },
                    payerSetsAmount = s.allowPayerAmount,
                    currency = s.selectedAccount?.currency.orEmpty(),
                    description = s.description.ifBlank { null },
                    expiresInHours = 72
                )
            },
            onSuccess = { result ->
                val selectedAccount = s.selectedAccount
                setState { copy(loading = false, amount = "", description = "", allowPayerAmount = false, selectedAccount = null) }
                postEffect(CreateRequestEffect.ShowSuccess(UiText.of(Res.string.request_created)))
                postEffect(CreateRequestEffect.NavigateToShare(
                    requestId = result.id,
                    amount = result.amount.orEmpty(),
                    allowPayerAmount = result.allowPayerAmount,
                    description = result.description.orEmpty(),
                    accountId = selectedAccount?.id ?: result.account.id,
                    paymentLink = result.paymentLink,
                    token = result.token,
                    currency = selectedAccount?.currency.orEmpty()
                ))
            }
        ).invokeOnCompletion { setState { copy(loading = false) } }
    }

    private fun onAccountAdded(account: Account) {
        val updated = state.value.accounts + account
        setState { copy(accounts = updated, selectedAccount = account) }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, error = UiText.orElse(e.message, Res.string.create_request_failed)) }
        postEffect(CreateRequestEffect.ShowError(UiText.orElse(e.message, Res.string.error_generic)))
    }
}
