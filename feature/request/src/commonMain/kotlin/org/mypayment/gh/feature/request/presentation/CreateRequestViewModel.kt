package org.mypayment.gh.feature.request.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCase

class CreateRequestViewModel(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val createPaymentRequestUseCase: CreatePaymentRequestUseCase
) : MviViewModel<CreateRequestIntent, CreateRequestState, CreateRequestEffect>(
    initialState = CreateRequestState()
) {

    init {
        loadAccounts()
    }

    override suspend fun handleIntent(intent: CreateRequestIntent) {
        when (intent) {
            is CreateRequestIntent.SelectAccount -> selectAccount(intent.accountId)
            is CreateRequestIntent.UpdateAmount -> updateAmount(intent.amount)
            is CreateRequestIntent.UpdateDescription -> updateDescription(intent.description)
            is CreateRequestIntent.ToggleAllowPayerAmount -> toggleAllowPayerAmount(intent.allow)
            CreateRequestIntent.CreatePaymentRequest -> createPaymentRequest()
            CreateRequestIntent.NavigateToAddAccount -> postEffect(CreateRequestEffect.NavigateToAddAccount)
            is CreateRequestIntent.OnAccountAdded -> {
                onAccountAdded(intent.account)
            }
        }
    }

    private fun loadAccounts() {
        launchApi(
            call = { getAccountsUseCase() },
            onSuccess = { accounts ->
                setState { copy(accounts = accounts) }
            }
        )
    }

    private fun handleAccountAdded(account: Account) {
        // Add the new account to the list
        val updatedAccounts = state.value.accounts + account
        setState {
            copy(
                accounts = updatedAccounts,
                selectedAccount = account// Auto-select the new account
            )
        }
    }

    private fun selectAccount(accountId: Long?) {
        setState {
            copy(
                selectedAccount = accounts.find { it.id == accountId },
                error = null
            )
        }
    }

    private fun updateAmount(amount: String) {
        val filtered = amount.filter { it.isDigit() || it == '.' }
        val dotCount = filtered.count { it == '.' }
        if (dotCount > 1) return

        val parts = filtered.split(".")
        if (parts.size == 2 && parts[1].length > 2) return

        setState { copy(amount = filtered, error = null) }
    }

    private fun updateDescription(description: String) {
        setState { copy(description = description, error = null) }
    }

    private fun toggleAllowPayerAmount(allow: Boolean) {
        setState {
            copy(
                allowPayerAmount = allow,
                amount = if (allow) "" else amount,
                error = null
            )
        }
    }

    private fun createPaymentRequest() {
        val currentState = state.value

        if (currentState.selectedAccount == null) {
            setState { copy(error = "Please select an account") }
            return
        }

        if (currentState.description.isBlank()) {
            setState { copy(error = "Please enter a description") }
            return
        }

        if (!currentState.allowPayerAmount && currentState.amount.isBlank()) {
            setState { copy(error = "Please enter an amount") }
            return
        }

        setState { copy(loading = true, error = null) }

        launchApi(
            call = {
                createPaymentRequestUseCase(
                    accountId = currentState.selectedAccount.id,
                    amount = currentState.amount,
                    allowPayerAmount = currentState.allowPayerAmount,
                    description = currentState.description
                )
            },
            onSuccess = { result ->
                setState {
                    copy(
                        loading = false,
                        amount = "",
                        description = "",
                        allowPayerAmount = false
                    )
                }
                postEffect(CreateRequestEffect.ShowSuccess("Payment request created"))
                postEffect(CreateRequestEffect.NavigateToShare(
                    requestId = result.id,
                    amount = result.amount,
                    allowPayerAmount = result.allowPayerAmount,
                    description = result.description,
                    accountId = result.account.id,
                    paymentLink = result.paymentLink
                ))
            }
        )
    }

    private fun onAccountAdded(account: Account) {
        handleAccountAdded(account)
    }

    override fun onBusinessError(e: BusinessException) {
        setState {
            copy(
                loading = false,
                error = e.message ?: "Failed to create payment request"
            )
        }
        postEffect(CreateRequestEffect.ShowError(e.message ?: "An error occurred"))
    }
}

