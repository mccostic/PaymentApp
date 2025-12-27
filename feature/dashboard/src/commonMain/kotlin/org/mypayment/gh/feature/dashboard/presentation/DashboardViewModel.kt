package org.mypayment.gh.feature.dashboard.presentation


import kotlinx.datetime.DateTimePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase

class DashboardViewModel(
    private val getAccountsUseCase: GetAccountsUseCase
) : MviViewModel<DashboardIntent, DashboardState, DashboardEffect>(
    initialState = DashboardState()
) {

    init {
        loadAccounts()
        loadTransactions()
    }

    override suspend fun handleIntent(intent: DashboardIntent) {
        when (intent) {
            is DashboardIntent.SelectTab -> {
                setState { copy(selectedTab = intent.tab) }
            }

            is DashboardIntent.SelectAccount -> {
                val account = state.value.accounts.find { it.id == intent.accountId }
                setState { copy(selectedAccount = account, error = null) }
            }

            is DashboardIntent.UpdateAmount -> {
                setState { copy(amount = intent.amount, error = null) }
            }

            is DashboardIntent.UpdateDescription -> {
                setState { copy(description = intent.description, error = null) }
            }

            is DashboardIntent.ToggleAllowPayerAmount -> {
                setState {
                    copy(
                        allowPayerAmount = intent.allow,
                        amount = if (intent.allow) "" else amount,
                        error = null
                    )
                }
            }

            DashboardIntent.CreatePaymentRequest -> createRequest()

            DashboardIntent.NavigateToAddAccount -> {
                postEffect(DashboardEffect.NavigateToAddAccount)
            }

            is DashboardIntent.LoadTransactions -> {
                loadTransactions(intent.refresh)
            }

            // NEW: Handle account added
            is DashboardIntent.OnAccountAdded -> {
                handleAccountAdded(intent.account)
            }
        }
    }

    private fun loadAccounts() {
        launchApi(
            call = { getAccountsUseCase() },
            onSuccess = { accounts ->
                setState {
                    copy(accounts = accounts.map { it.toPaymentAccount() })
                }
            }
        )
    }

    private fun handleAccountAdded(account: Account) {
        // Add the new account to the list
        val updatedAccounts = state.value.accounts + account.toPaymentAccount()
        setState {
            copy(
                accounts = updatedAccounts,
                selectedAccount = account.toPaymentAccount() // Auto-select the new account
            )
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun loadTransactions(refresh: Boolean = false) {
        // Mock data for now
        setState {
            copy(transactions = listOf(
                Transaction(
                    id = 1,
                    amount = "25.00",
                    description = "Dinner split",
                    status = TransactionStatus.PAID,
                    date = Clock.System.now().toEpochMilliseconds(),
                    accountName = "MTN 7890"
                ),
                Transaction(
                    id = 2,
                    amount = "15.50",
                    description = "Coffee",
                    status = TransactionStatus.PENDING,
                    date = Clock.System.now().toEpochMilliseconds(),
                    accountName = "GCB 4321"
                )
            ))
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun createRequest() {
        val currentState = state.value

        // Validation
        if (currentState.selectedAccount == null) {
            setState { copy(error = "Please select an account") }
            return
        }

        if (!currentState.allowPayerAmount && currentState.amount.isBlank()) {
            setState { copy(error = "Please enter an amount") }
            return
        }

        if (currentState.description.isBlank()) {
            setState { copy(error = "Please enter a description") }
            return
        }

        setState { copy(loading = true, error = null) }

        launchGuarded {
            kotlinx.coroutines.delay(1000)

            val requestId = "REQ${Clock.System.now().toEpochMilliseconds()}"
            setState {
                copy(
                    loading = false,
                    createdRequestId = requestId,
                    amount = "",
                    description = "",
                    allowPayerAmount = false
                )
            }
            postEffect(DashboardEffect.NavigateToShare(requestId))
            postEffect(DashboardEffect.ShowSuccess("Payment request created"))
        }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, error = e.message ?: "An error occurred") }
    }
}

// Extension function to convert domain Account to presentation PaymentAccount
private fun Account.toPaymentAccount(): PaymentAccount {
    return PaymentAccount(
        id = id,
        number = number,
        type = when (type) {
            org.mypayment.gh.feature.account.domain.model.AccountType.BANK -> AccountType.BANK
            org.mypayment.gh.feature.account.domain.model.AccountType.MOBILE_MONEY -> AccountType.MOBILE_MONEY
        },
        providerName = providerName,
        displayName = displayName
    )
}