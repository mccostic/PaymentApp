package org.mypayment.gh.feature.request.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.model.PaginatedResult
import org.mypayment.gh.feature.request.domain.PaymentRequestRepository
import org.mypayment.gh.feature.request.domain.model.PaymentRequest

interface GetPaymentRequestsUseCase {
    suspend operator fun invoke(page: Int = 1, perPage: Int = 20): ApiResult<PaginatedResult<PaymentRequest>>
}

class GetPaymentRequestsUseCaseImpl(
    private val repository: PaymentRequestRepository
) : GetPaymentRequestsUseCase {
    override suspend fun invoke(page: Int, perPage: Int): ApiResult<PaginatedResult<PaymentRequest>> =
        repository.getPaymentRequests(page, perPage)
}
