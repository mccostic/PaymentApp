package org.mypayment.gh.feature.request.domain

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.request.domain.model.PaymentRequest

interface PaymentRequestRepository {
    suspend fun getPaymentRequests(): ApiResult<List<PaymentRequest>>
    suspend fun getPaymentRequest(id: String): ApiResult<PaymentRequest>
    suspend fun createPaymentRequest(
        payoutAccountId: Int,
        amount: String?,
        payerSetsAmount: Boolean,
        currency: String,
        description: String?,
        expiresInHours: Int
    ): ApiResult<PaymentRequest>
}
