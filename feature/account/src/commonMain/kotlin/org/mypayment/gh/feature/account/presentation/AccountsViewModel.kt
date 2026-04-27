package org.mypayment.gh.feature.account.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.UpdateAccountUseCase

class AccountsViewModel(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val updateAccountUseCase: UpdateAccountUseCase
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

            is AccountsIntent.ShowAccountSheet -> setState {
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

    override fun onBusinessError(e: BusinessException) {
        setState { copy(isUpdatingAccount = false, updateError = e.message ?: "An error occurred") }
    }
}
