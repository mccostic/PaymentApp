package org.mypayment.gh.feature.request.domain

import com.mypayment.gh.core.network.ApiResult

interface PublicPayRepository {
    suspend fun getPaymentDetails(token: String): ApiResult<PublicPaymentDetails>
    suspend fun initiatePayment(token: String, payerPhone: String?, amount: Float?): ApiResult<PaymentAttemptResult>
}

data class PublicPaymentDetails(
    val token: String,
    val amount: String?,
    val currency: String,
    val payerSetsAmount: Boolean,
    val description: String?,
    val providerName: String?,
    val status: String
)

data class PaymentAttemptResult(
    val id: Long,
    val status: String,
    val message: String?
)
