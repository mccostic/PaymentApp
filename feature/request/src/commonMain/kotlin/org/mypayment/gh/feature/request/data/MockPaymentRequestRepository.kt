package org.mypayment.gh.feature.request.data

import com.mypayment.gh.core.mvi.util.AppConstants.HALF_A_SECOND
import com.mypayment.gh.core.mvi.util.AppConstants.MONEY_LINK
import com.mypayment.gh.core.mvi.util.AppConstants.NINE
import com.mypayment.gh.core.mvi.util.AppConstants.ONE
import com.mypayment.gh.core.mvi.util.AppConstants.ONE_SECOND
import com.mypayment.gh.core.mvi.util.AppConstants.REQ_ID_ACCEPTED_CHARACTERS
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.request.domain.PaymentRequestRepository
import org.mypayment.gh.feature.request.domain.model.PaymentRequest
import org.mypayment.gh.feature.request.domain.model.PaymentRequestStatus
import kotlin.random.Random

class MockPaymentRequestRepository : PaymentRequestRepository {
    private val paymentRequests = mutableMapOf<String, PaymentRequest>()

    override suspend fun getPaymentRequest(id: String): ApiResult<PaymentRequest> {
        delay(HALF_A_SECOND)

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
        delay(ONE_SECOND)

        val requestId = generateRequestId()
        val paymentLink = "${MONEY_LINK}/$requestId"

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

    private fun generateRequestId() = (ONE..NINE)
        .map { REQ_ID_ACCEPTED_CHARACTERS[Random.nextInt(REQ_ID_ACCEPTED_CHARACTERS.length)] }
        .joinToString("")
}
