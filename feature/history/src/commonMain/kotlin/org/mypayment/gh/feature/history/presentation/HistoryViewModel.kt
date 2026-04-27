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

    init {
        load()
    }

    override suspend fun handleIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.Load -> load(intent.refresh)
        }
    }

    private fun load(refresh: Boolean = false) {
        if (refresh) setState { copy(isRefreshing = true) }
        launchApi(
            call = { getPaymentRequestsUseCase() },
            onSuccess = { requests ->
                setState { copy(transactions = requests.map { it.toTransaction() }, isLoading = false) }
            }
        ).invokeOnCompletion { setState { copy(isRefreshing = false, isLoading = false) } }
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
        setState { copy(isRefreshing = false) }
    }
}
