package org.mypayment.gh.feature.share.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.share.domain.PaymentRequestRepository
import org.mypayment.gh.feature.share.domain.model.PaymentRequest
import org.mypayment.gh.feature.share.domain.model.PaymentRequestStatus
import kotlin.random.Random

class MockPaymentRequestRepository : PaymentRequestRepository {
    private val paymentRequests = mutableMapOf<String, PaymentRequest>()

    override suspend fun getPaymentRequest(id: String): ApiResult<PaymentRequest> {
        delay(500)

        val request = paymentRequests[id]
        return if (request != null) {
            ApiResult.Success(request)
        } else {
            ApiResult.Error(error = AppException.Unknown())
        }
    }

    override suspend fun createPaymentRequest(
        accountId: Long,
        amount: String,
        allowPayerAmount: Boolean,
        description: String
    ): ApiResult<PaymentRequest> {
        delay(1000)

        val requestId = generateRequestId()
        val paymentLink = "https://moneylink.app/pay/$requestId"

        val mockAccount = Account(
            id = accountId,
            number = "1234567890",
            type = AccountType.MOBILE_MONEY,
            providerId = "mtn",
            providerName = "MTN Mobile Money",
            displayName = "MTN 7890"
        )

        val paymentRequest = PaymentRequest(
            id = requestId,
            amount = amount,
            allowPayerAmount = allowPayerAmount,
            description = description,
            account = mockAccount,
            paymentLink = paymentLink,
            status = PaymentRequestStatus.PENDING
        )

        paymentRequests[requestId] = paymentRequest
        return ApiResult.Success(paymentRequest)
    }

    private fun generateRequestId(): String {
        val chars = "abcdefghijklmnopqrstuvwxyz0123456789"
        return (1..9)
            .map { chars[Random.nextInt(chars.length)] }
            .joinToString("")
    }
}
