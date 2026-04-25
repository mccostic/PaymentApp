package org.mypayment.gh.feature.request.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.request.domain.PaymentRequestRepository
import org.mypayment.gh.feature.request.domain.model.PaymentRequest

interface GetPaymentRequestsUseCase {
    suspend operator fun invoke(): ApiResult<List<PaymentRequest>>
}

class GetPaymentRequestsUseCaseImpl(
    private val repository: PaymentRequestRepository
) : GetPaymentRequestsUseCase {
    override suspend fun invoke(): ApiResult<List<PaymentRequest>> =
        repository.getPaymentRequests()
}
