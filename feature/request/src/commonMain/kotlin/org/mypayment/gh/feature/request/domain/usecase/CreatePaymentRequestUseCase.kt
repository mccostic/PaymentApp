package org.mypayment.gh.feature.request.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.request.domain.PaymentRequestRepository
import org.mypayment.gh.feature.request.domain.model.PaymentRequest

interface CreatePaymentRequestUseCase {
    suspend operator fun invoke(
        accountId: Long,
        amount: String,
        allowPayerAmount: Boolean,
        description: String
    ): ApiResult<PaymentRequest>
}

class CreatePaymentRequestUseCaseImpl(
    private val repository: PaymentRequestRepository
) : CreatePaymentRequestUseCase {
    override suspend fun invoke(
        accountId: Long,
        amount: String,
        allowPayerAmount: Boolean,
        description: String
    ): ApiResult<PaymentRequest> {
        return repository.createPaymentRequest(
            accountId = accountId,
            amount = amount,
            allowPayerAmount = allowPayerAmount,
            description = description
        )
    }
}