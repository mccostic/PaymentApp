package org.mypayment.gh.feature.account.presentation

import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.usecase.SetAccountActiveUseCase
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.UpdateAccountUseCase

class AccountsViewModel(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val updateAccountUseCase: UpdateAccountUseCase,
    private val setAccountActiveUseCase: SetAccountActiveUseCase
) : MviViewModel<AccountsIntent, AccountsState, AccountsEffect>(
    initialState = AccountsState()
) {

    init {
        loadAccounts()
    }

    override suspend fun handleIntent(intent: AccountsIntent) {
        when (intent) {
            is AccountsIntent.LoadAccounts -> loadAccounts(intent.refresh)
            AccountsIntent.LoadMore -> loadMore()

            is AccountsIntent.ShowAccountSheet -> if (!intent.account.isActive) {
                setState { copy(accountToReactivate = intent.account) }
            } else setState {
                copy(
                    editingAccount = intent.account,
                    editLabel = intent.account.accountLabel.orEmpty(),
                    editIsDefault = intent.account.isDefault,
                    updateError = null
                )
            }

            AccountsIntent.HideAccountSheet -> setState {
                copy(editingAccount = null, updateError = null)
            }

            is AccountsIntent.UpdateEditLabel -> setState { copy(editLabel = intent.label) }

            is AccountsIntent.ToggleEditDefault -> setState { copy(editIsDefault = intent.isDefault) }

            AccountsIntent.SaveAccountChanges -> saveAccountChanges()

            is AccountsIntent.AskToDeactivate -> setState { copy(accountToDeactivate = intent.account) }

            AccountsIntent.CancelDeactivate -> setState { copy(accountToDeactivate = null) }

            AccountsIntent.ConfirmDeactivate -> deactivate()

            AccountsIntent.CancelReactivate -> setState { copy(accountToReactivate = null) }

            AccountsIntent.ConfirmReactivate -> reactivate()

            AccountsIntent.NavigateToAddAccount -> postEffect(AccountsEffect.NavigateToAddAccount)

            is AccountsIntent.RequestPaymentForAccount ->
                postEffect(AccountsEffect.RequestPaymentForAccount(intent.accountId))

            is AccountsIntent.AccountAdded -> setState {
                copy(accounts = accounts + intent.account)
            }
        }
    }

    private fun loadAccounts(refresh: Boolean = false) {
        if (refresh) setState { copy(isRefreshing = true) }
        launchApi(
            call = { getAccountsUseCase(page = 1) },
            onSuccess = { result ->
                setState {
                    copy(
                        accounts = result.data,
                        currentPage = 1,
                        hasNextPage = result.pagination.hasNext,
                        isLoading = false
                    )
                }
            }
        ).invokeOnCompletion { setState { copy(isRefreshing = false, isLoading = false) } }
    }

    private fun loadMore() {
        val s = state.value
        if (!s.hasNextPage || s.isLoadingMore) return
        val nextPage = s.currentPage + 1
        setState { copy(isLoadingMore = true) }
        launchApi(
            call = { getAccountsUseCase(page = nextPage) },
            onSuccess = { result ->
                setState {
                    copy(
                        accounts = accounts + result.data,
                        currentPage = result.pagination.page,
                        hasNextPage = result.pagination.hasNext,
                        isLoadingMore = false
                    )
                }
            }
        ).invokeOnCompletion { setState { copy(isLoadingMore = false) } }
    }

    private fun saveAccountChanges() {
        val s = state.value
        val account = s.editingAccount ?: return
        if (!s.hasChanges) return
        setState { copy(isUpdatingAccount = true, updateError = null) }
        launchApi(
            call = {
                updateAccountUseCase(
                    id = account.id.toInt(),
                    isDefault = s.editIsDefault.takeIf { s.isDefaultChanged },
                    // An empty string clears the label; null leaves it as it is.
                    accountLabel = s.editLabel.trim().takeIf { s.isLabelChanged }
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

    private fun deactivate() {
        val account = state.value.accountToDeactivate ?: return
        setState { copy(accountToDeactivate = null) }
        setActive(account, isActive = false)
    }

    private fun reactivate() {
        val account = state.value.accountToReactivate ?: return
        setState { copy(accountToReactivate = null) }
        setActive(account, isActive = true)
    }

    private fun setActive(account: Account, isActive: Boolean) {
        if (state.value.busyAccountId != null) return
        setState { copy(busyAccountId = account.id) }
        launchApi(
            call = { setAccountActiveUseCase(account.id, isActive) },
            onSuccess = {
                setState {
                    copy(accounts = accounts.map { if (it.id == account.id) it.copy(isActive = isActive) else it })
                }
            }
        ).invokeOnCompletion { setState { copy(busyAccountId = null) } }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(isUpdatingAccount = false, updateError = e.message ?: "An error occurred") }
    }
}
