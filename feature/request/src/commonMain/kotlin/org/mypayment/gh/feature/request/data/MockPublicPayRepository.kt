package org.mypayment.gh.feature.request.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.request.domain.PaymentAttemptResult
import org.mypayment.gh.feature.request.domain.PublicPayRepository
import org.mypayment.gh.feature.request.domain.PublicPaymentDetails

class MockPublicPayRepository : PublicPayRepository {

    override suspend fun getPaymentDetails(token: String): ApiResult<PublicPaymentDetails> {
        delay(800)
        return if (token.isNotBlank()) {
            ApiResult.Success(
                PublicPaymentDetails(
                    token = token,
                    amount = "25.00",
                    currency = "EUR",
                    payerSetsAmount = false,
                    description = "Payment request",
                    providerName = "MTN Mobile Money",
                    status = "pending"
                )
            )
        } else {
            ApiResult.Error(AppException.NotFound())
        }
    }

    override suspend fun initiatePayment(
        token: String,
        payerPhone: String?,
        amount: Float?
    ): ApiResult<PaymentAttemptResult> {
        delay(1000)
        return ApiResult.Success(
            PaymentAttemptResult(id = 1, status = "pending", message = "Payment initiated successfully")
        )
    }
}
