package org.mypayment.gh.feature.request.presentation

import org.mypayment.gh.feature.account.domain.usecase.DeactivateAccountUseCase
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.onError
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCase

class CreateRequestViewModel(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val createPaymentRequestUseCase: CreatePaymentRequestUseCase,
    private val deactivateAccountUseCase: DeactivateAccountUseCase
) : MviViewModel<CreateRequestIntent, CreateRequestState, CreateRequestEffect>(
    initialState = CreateRequestState()
) {

    init {
        loadAccounts()
        launchGuarded {
            deactivateAccountUseCase.deactivatedIds.collect { removeAccounts(it) }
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
                setState { copy(accounts = sorted, isLoadingAccounts = false) }
            }
        ).invokeOnCompletion { setState { copy(isLoadingAccounts = false) } }
    }

    private fun retryLoadAccounts() {
        if (state.value.isLoadingAccounts) return
        setState { copy(isLoadingAccounts = true, accountsLoadFailed = false) }
        loadAccounts()
    }

    private fun removeAccounts(ids: Set<Long>) {
        setState {
            copy(
                accounts = accounts.filterNot { it.id in ids },
                selectedAccount = selectedAccount?.takeUnless { it.id in ids }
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
            setState { copy(error = "Please select an account") }
            return
        }

        if (!s.allowPayerAmount && s.amount.isBlank()) {
            setState { copy(error = "Please enter an amount") }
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
                postEffect(CreateRequestEffect.ShowSuccess("Payment request created"))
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
        setState { copy(loading = false, error = e.message ?: "Failed to create payment request") }
        postEffect(CreateRequestEffect.ShowError(e.message ?: "An error occurred"))
    }
}
