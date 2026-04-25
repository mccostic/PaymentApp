package org.mypayment.gh.feature.request.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PublicPayDetailsResponse(
    val ok: Boolean? = null,
    val data: PublicPayDetailsDto? = null
)

@Serializable
data class PublicPayDetailsDto(
    val token: String,
    val amount: String? = null,
    val currency: String = "EUR",
    @SerialName("payer_sets_amount") val payerSetsAmount: Boolean = false,
    val description: String? = null,
    val status: String = "pending",
    @SerialName("payout_account") val payoutAccount: PublicPayAccountDto? = null
)

@Serializable
data class PublicPayAccountDto(
    val id: Long,
    @SerialName("account_number") val accountNumber: String,
    val provider: PublicPayProviderDto? = null
)

@Serializable
data class PublicPayProviderDto(
    val id: Int,
    val name: String
)

@Serializable
data class InitiatePaymentRequest(
    @SerialName("payer_phone") val payerPhone: String? = null,
    val amount: Float? = null
)

@Serializable
data class PaymentAttemptResponse(
    val ok: Boolean? = null,
    val data: PaymentAttemptDto? = null
)

@Serializable
data class PaymentAttemptDto(
    val id: Long,
    val status: String = "pending",
    val message: String? = null
)
