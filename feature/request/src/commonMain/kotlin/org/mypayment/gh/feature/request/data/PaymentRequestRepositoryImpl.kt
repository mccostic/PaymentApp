package org.mypayment.gh.feature.request.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.defaultPagination
import com.mypayment.gh.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.request.data.model.CreatePaymentRequestBody
import org.mypayment.gh.feature.request.data.model.CreatePaymentRequestResponse
import org.mypayment.gh.feature.request.data.model.PaymentRequestAccountDto
import org.mypayment.gh.feature.request.data.model.PaymentRequestDto
import org.mypayment.gh.feature.request.data.model.PaymentRequestResponse
import org.mypayment.gh.feature.request.data.model.PaymentRequestsResponse
import org.mypayment.gh.feature.request.domain.PaymentRequestRepository
import org.mypayment.gh.feature.request.domain.model.PaymentRequest
import org.mypayment.gh.feature.request.domain.model.PaymentRequestStatus

class PaymentRequestRepositoryImpl(
    private val http: HttpClient,
    private val base: String
) : PaymentRequestRepository {

    override suspend fun getPaymentRequests(page: Int, perPage: Int): ApiResult<PaginatedResult<PaymentRequest>> =
        safeApiCall(Dispatchers.IO) {
            val response: PaymentRequestsResponse = http.get("$base/api/payment-requests") {
                url {
                    parameters.append("page", page.toString())
                    parameters.append("per_page", perPage.toString())
                }
            }.body()
            PaginatedResult(
                data = response.paymentRequests.orEmpty().map { it.toDomain() },
                pagination = response.pagination?.toInfo() ?: defaultPagination(page)
            )
        }

    override suspend fun getPaymentRequest(id: String): ApiResult<PaymentRequest> =
        safeApiCall(Dispatchers.IO) {
            val response: PaymentRequestResponse = http.get("$base/api/payment-requests/$id").body()
            response.data?.toDomain() ?: error("Payment request not found")
        }

    override suspend fun createPaymentRequest(
        payoutAccountId: Int,
        amount: String?,
        payerSetsAmount: Boolean,
        currency: String,
        description: String?,
        expiresInHours: Int
    ): ApiResult<PaymentRequest> = safeApiCall(Dispatchers.IO) {
        val amountFloat = amount?.toFloatOrNull()
        val response: CreatePaymentRequestResponse = http.post("$base/api/payment-requests") {
            contentType(ContentType.Application.Json)
            setBody(CreatePaymentRequestBody(
                payoutAccountId = payoutAccountId,
                amount = amountFloat,
                payerSetsAmount = payerSetsAmount,
                currency = currency,
                description = description,
                expiresInHours = expiresInHours
            ))
        }.body()
        val id = response.id ?: error("No payment request ID in response")
        val paymentLink = response.paymentLink ?: error("No payment link in response")
        PaymentRequest(
            id = id.toString(),
            amount = amount,
            currency = currency,
            allowPayerAmount = payerSetsAmount,
            description = description,
            account = Account(
                id = payoutAccountId.toLong(),
                number = "",
                type = AccountType.BANK,
                providerId = payoutAccountId.toString(),
                providerName = "",
                displayName = ""
            ),
            paymentLink = paymentLink,
            token = id.toString()
        )
    }

    private fun PaymentRequestDto.toDomain(): PaymentRequest {
        val account = payoutAccount?.toDomain() ?: Account(
            id = payoutAccountId?.toLong() ?: 0L,
            number = "",
            type = AccountType.BANK,
            providerId = payoutAccountId?.toString() ?: "",
            providerName = "",
            displayName = ""
        )
        val statusEnum = when (status.lowercase()) {
            "paid" -> PaymentRequestStatus.PAID
            "expired" -> PaymentRequestStatus.EXPIRED
            "cancelled" -> PaymentRequestStatus.CANCELLED
            else -> PaymentRequestStatus.PENDING
        }
        val createdAtMillis = createdAt?.let {
            runCatching {
                LocalDateTime.parse(it.replace(" ", "T"))
                    .toInstant(TimeZone.UTC)
                    .toEpochMilliseconds()
            }.getOrNull()
        } ?: 0L
        val resolvedToken = token ?: id.toString()
        return PaymentRequest(
            id = id.toString(),
            amount = amount,
            currency = currency,
            allowPayerAmount = isAmountFlexible == 1,
            description = description,
            account = account,
            paymentLink = paymentLink ?: "https://bankapi.pbadministration.nl/pay/$resolvedToken",
            token = resolvedToken,
            status = statusEnum,
            createdAt = createdAtMillis
        )
    }

    private fun PaymentRequestAccountDto.toDomain(): Account {
        val providerType = if (provider?.type == "mobile_money") AccountType.MOBILE_MONEY else AccountType.BANK
        return Account(
            id = id,
            number = accountNumber,
            type = providerType,
            providerId = provider?.id?.toString() ?: "",
            providerName = provider?.name ?: "",
            displayName = accountLabel ?: "${provider?.name ?: ""} ${accountNumber.takeLast(4)}",
            isDefault = isDefault,
            accountHolderName = accountHolderName
        )
    }
}
