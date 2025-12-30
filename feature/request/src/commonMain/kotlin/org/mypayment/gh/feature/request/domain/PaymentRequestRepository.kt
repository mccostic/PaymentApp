package org.mypayment.gh.feature.request.domain

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.request.domain.model.PaymentRequest

interface PaymentRequestRepository {
    suspend fun getPaymentRequest(id: String): ApiResult<PaymentRequest>
    suspend fun createPaymentRequest(
        accountId: Long,
        amount: String,
        allowPayerAmount: Boolean,
        description: String
    ): ApiResult<PaymentRequest>
}
