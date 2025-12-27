package org.mypayment.gh.feature.share.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.share.domain.PaymentRequestRepository
import org.mypayment.gh.feature.share.domain.model.PaymentRequest

interface GeneratePaymentLinkUseCase {
    suspend operator fun invoke(paymentRequestId: String): ApiResult<PaymentRequest>
}

class GeneratePaymentLinkUseCaseImpl(
    private val repository: PaymentRequestRepository
) : GeneratePaymentLinkUseCase {
    override suspend fun invoke(paymentRequestId: String): ApiResult<PaymentRequest> {
        return repository.getPaymentRequest(paymentRequestId)
    }
}
