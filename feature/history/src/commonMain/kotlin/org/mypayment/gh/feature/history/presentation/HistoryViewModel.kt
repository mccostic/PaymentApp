package org.mypayment.gh.feature.history.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.history.domain.model.Transaction
import org.mypayment.gh.feature.history.domain.model.TransactionStatus
import org.mypayment.gh.feature.request.domain.model.PaymentRequest
import org.mypayment.gh.feature.request.domain.model.PaymentRequestStatus
import org.mypayment.gh.feature.request.domain.usecase.GetPaymentRequestsUseCase

class HistoryViewModel(
    private val getPaymentRequestsUseCase: GetPaymentRequestsUseCase
) : MviViewModel<HistoryIntent, HistoryState, HistoryEffect>(
    initialState = HistoryState()
) {

    override suspend fun handleIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.Load -> load(intent.refresh)
            HistoryIntent.LoadMore -> loadMore()
        }
    }

    private fun load(refresh: Boolean = false) {
        if (refresh) setState { copy(isRefreshing = true) }
        launchApi(
            call = { getPaymentRequestsUseCase(page = 1) },
            onSuccess = { result ->
                setState {
                    copy(
                        transactions = result.data.map { it.toTransaction() },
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
            call = { getPaymentRequestsUseCase(page = nextPage) },
            onSuccess = { result ->
                setState {
                    copy(
                        // A request created since page 1 was loaded shifts items onto this page.
                        transactions = (transactions + result.data.map { it.toTransaction() }).distinctBy { it.id },
                        currentPage = result.pagination.page,
                        hasNextPage = result.pagination.hasNext,
                        isLoadingMore = false
                    )
                }
            }
        ).invokeOnCompletion { setState { copy(isLoadingMore = false) } }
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

    override fun onBusinessError(e: BusinessException) {
        setState { copy(isRefreshing = false, isLoadingMore = false) }
    }
}
