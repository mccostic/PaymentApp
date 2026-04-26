package org.mypayment.gh.feature.dashboard.presentation

import com.mypayment.gh.core.designsystem.ThemeStore
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.mvi.util.AppConstants.ONE_SECOND
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.UserStore
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.UpdateAccountUseCase
import org.mypayment.gh.feature.auth.domain.LogoutUseCase
import org.mypayment.gh.feature.request.domain.model.PaymentRequest
import org.mypayment.gh.feature.request.domain.model.PaymentRequestStatus
import org.mypayment.gh.feature.request.domain.usecase.GetPaymentRequestsUseCase
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class DashboardViewModel(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getPaymentRequestsUseCase: GetPaymentRequestsUseCase,
    private val userStore: UserStore,
    private val updateAccountUseCase: UpdateAccountUseCase,
    private val themeStore: ThemeStore
) : MviViewModel<DashboardIntent, DashboardState, DashboardEffect>(
    initialState = DashboardState()
) {

    init {
        loadAccounts()
        loadTransactions()
        setState {
            copy(
                userPhone = userStore.getPhone(),
                userFirstName = userStore.getFirstName(),
                userLastName = userStore.getLastName(),
                themePreference = themeStore.preference
            )
        }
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

            is DashboardIntent.LoadTransactions -> loadTransactions(intent.refresh)

            is DashboardIntent.LoadAccounts -> loadAccounts(intent.refresh)

            DashboardIntent.Logout -> logout()

            is DashboardIntent.AccountAdded -> {
                val updated = state.value.accounts + intent.account
                setState { copy(accounts = updated) }
            }

            is DashboardIntent.ShowAccountSheet -> setState {
                copy(
                    editingAccount = intent.account,
                    editLabel = intent.account.accountLabel.orEmpty(),
                    editIsDefault = intent.account.isDefault,
                    updateError = null
                )
            }

            DashboardIntent.HideAccountSheet -> setState {
                copy(editingAccount = null, updateError = null)
            }

            is DashboardIntent.UpdateEditLabel -> setState { copy(editLabel = intent.label) }

            is DashboardIntent.ToggleEditDefault -> setState { copy(editIsDefault = intent.isDefault) }

            DashboardIntent.SaveAccountChanges -> saveAccountChanges()

            is DashboardIntent.RequestPaymentForAccount -> setState {
                copy(selectedTab = 0, pendingRequestAccountId = intent.accountId)
            }

            DashboardIntent.ClearPendingAccount -> setState { copy(pendingRequestAccountId = null) }

            is DashboardIntent.SetTheme -> {
                themeStore.preference = intent.pref
                setState { copy(themePreference = intent.pref) }
            }
        }
    }

    private fun loadAccounts(refresh: Boolean = false) {
        if (refresh) setState { copy(isRefreshingAccounts = true) }
        launchApi(
            call = { getAccountsUseCase() },
            onSuccess = { accounts -> setState { copy(accounts = accounts) } }
        ).invokeOnCompletion { setState { copy(isRefreshingAccounts = false) } }
    }

    private fun loadTransactions(refresh: Boolean = false) {
        if (refresh) setState { copy(isRefreshingHistory = true) }
        launchApi(
            call = { getPaymentRequestsUseCase() },
            onSuccess = { requests ->
                setState { copy(transactions = requests.map { it.toTransaction() }) }
            }
        ).invokeOnCompletion { setState { copy(isRefreshingHistory = false) } }
    }

    private fun PaymentRequest.toTransaction(): Transaction {
        val status = when (status) {
            PaymentRequestStatus.PAID -> TransactionStatus.PAID
            PaymentRequestStatus.CANCELLED -> TransactionStatus.CANCELLED
            PaymentRequestStatus.EXPIRED -> TransactionStatus.EXPIRED
            PaymentRequestStatus.PENDING -> TransactionStatus.PENDING
        }
        return Transaction(
            id = id.toLongOrNull() ?: 0L,
            amount = amount.orEmpty(),
            description = description.orEmpty(),
            status = status,
            date = createdAt,
            accountName = account.displayName,
            allowPayerAmount = allowPayerAmount,
            currency = currency
        )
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
            kotlinx.coroutines.delay(ONE_SECOND)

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
            //postEffect(DashboardEffect.NavigateToShare(requestId))
            postEffect(DashboardEffect.ShowSuccess("Payment request created"))
        }
    }

    private fun saveAccountChanges() {
        val s = state.value
        val account = s.editingAccount ?: return
        setState { copy(isUpdatingAccount = true, updateError = null) }
        launchApi(
            call = {
                updateAccountUseCase(
                    id = account.id.toInt(),
                    isDefault = s.editIsDefault,
                    accountLabel = s.editLabel.ifBlank { null }
                )
            },
            onSuccess = { updated ->
                val refreshed = state.value.accounts.map { if (it.id == updated.id) updated else it }
                setState {
                    copy(
                        accounts = refreshed,
                        editingAccount = null,
                        isUpdatingAccount = false
                    )
                }
            }
        ).invokeOnCompletion { setState { copy(isUpdatingAccount = false) } }
    }

    private fun logout() {
        setState { copy(loading = true) }
        launchApi(
            call = { logoutUseCase.invoke() },
            onSuccess = {
                setState { copy(loading = false) }
                postEffect(DashboardEffect.NavigateToLogin)
            }
        ).invokeOnCompletion { setState { copy(loading = false) } }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, error = e.message ?: "An error occurred") }
    }
}


