package org.mypayment.gh.feature.request.data

import com.mypayment.gh.core.network.ApiResult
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
import org.mypayment.gh.feature.request.data.model.InitiatePaymentRequest
import org.mypayment.gh.feature.request.data.model.PaymentAttemptResponse
import org.mypayment.gh.feature.request.data.model.PublicPayDetailsResponse
import org.mypayment.gh.feature.request.domain.PaymentAttemptResult
import org.mypayment.gh.feature.request.domain.PublicPayRepository
import org.mypayment.gh.feature.request.domain.PublicPaymentDetails

class PublicPayRepositoryImpl(
    private val http: HttpClient,
    private val base: String
) : PublicPayRepository {

    override suspend fun getPaymentDetails(token: String): ApiResult<PublicPaymentDetails> =
        safeApiCall(Dispatchers.IO) {
            val response: PublicPayDetailsResponse = http.get("$base/api/pay/$token").body()
            val dto = response.data ?: error("No data")
            PublicPaymentDetails(
                token = dto.token,
                amount = dto.amount,
                currency = dto.currency,
                payerSetsAmount = dto.payerSetsAmount,
                description = dto.description,
                providerName = dto.payoutAccount?.provider?.name,
                status = dto.status
            )
        }

    override suspend fun initiatePayment(
        token: String,
        payerPhone: String?,
        amount: Float?
    ): ApiResult<PaymentAttemptResult> = safeApiCall(Dispatchers.IO) {
        val response: PaymentAttemptResponse = http.post("$base/api/pay/$token/initiate") {
            contentType(ContentType.Application.Json)
            setBody(InitiatePaymentRequest(payerPhone = payerPhone, amount = amount))
        }.body()
        val dto = response.data ?: error("No data")
        PaymentAttemptResult(id = dto.id, status = dto.status, message = dto.message)
    }
}
