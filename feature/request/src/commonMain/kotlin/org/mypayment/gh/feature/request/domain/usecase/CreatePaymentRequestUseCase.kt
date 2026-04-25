package org.mypayment.gh.feature.request.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.request.domain.PaymentRequestRepository
import org.mypayment.gh.feature.request.domain.model.PaymentRequest

interface CreatePaymentRequestUseCase {
    suspend operator fun invoke(
        payoutAccountId: Int,
        amount: String?,
        payerSetsAmount: Boolean,
        currency: String,
        description: String?,
        expiresInHours: Int
    ): ApiResult<PaymentRequest>
}

class CreatePaymentRequestUseCaseImpl(
    private val repository: PaymentRequestRepository
) : CreatePaymentRequestUseCase {
    override suspend fun invoke(
        payoutAccountId: Int,
        amount: String?,
        payerSetsAmount: Boolean,
        currency: String,
        description: String?,
        expiresInHours: Int
    ): ApiResult<PaymentRequest> = repository.createPaymentRequest(
        payoutAccountId = payoutAccountId,
        amount = amount,
        payerSetsAmount = payerSetsAmount,
        currency = currency,
        description = description,
        expiresInHours = expiresInHours
    )
}
