package org.mypayment.gh.feature.request.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.PaginationInfo
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.request.domain.PaymentRequestRepository
import org.mypayment.gh.feature.request.domain.model.PaymentRequest
import org.mypayment.gh.feature.request.domain.model.PaymentRequestStatus
import kotlin.random.Random

class MockPaymentRequestRepository : PaymentRequestRepository {
    private val paymentRequests = mutableMapOf<String, PaymentRequest>()

    override suspend fun getPaymentRequests(page: Int, perPage: Int): ApiResult<PaginatedResult<PaymentRequest>> {
        delay(500)
        val all = paymentRequests.values.toList()
        val paged = all.drop((page - 1) * perPage).take(perPage)
        val totalPages = (all.size + perPage - 1) / perPage
        return ApiResult.Success(
            PaginatedResult(
                data = paged,
                pagination = PaginationInfo(
                    page = page,
                    perPage = perPage,
                    total = all.size,
                    totalPages = totalPages,
                    hasNext = page < totalPages,
                    hasPrev = page > 1
                )
            )
        )
    }

    override suspend fun getPaymentRequest(id: String): ApiResult<PaymentRequest> {
        delay(500)
        val request = paymentRequests[id]
        return if (request != null) {
            ApiResult.Success(request)
        } else {
            ApiResult.Error(AppException.NotFound())
        }
    }

    override suspend fun createPaymentRequest(
        payoutAccountId: Int,
        amount: String?,
        payerSetsAmount: Boolean,
        currency: String,
        description: String?,
        expiresInHours: Int
    ): ApiResult<PaymentRequest> {
        delay(1000)
        val token = (1..12).map { "abcdefghijklmnopqrstuvwxyz0123456789"[Random.nextInt(36)] }.joinToString("")
        val mockAccount = Account(
            id = payoutAccountId.toLong(),
            number = "1234567890",
            type = AccountType.MOBILE_MONEY,
            providerId = "1",
            providerName = "MTN Mobile Money",
            displayName = "MTN 7890"
        )
        val request = PaymentRequest(
            id = token,
            amount = amount,
            currency = currency,
            allowPayerAmount = payerSetsAmount,
            description = description,
            account = mockAccount,
            paymentLink = "https://bankapi.pbadministration.nl/pay/$token",
            token = token,
            status = PaymentRequestStatus.PENDING,
            expiresInHours = expiresInHours
        )
        paymentRequests[token] = request
        return ApiResult.Success(request)
    }
}
