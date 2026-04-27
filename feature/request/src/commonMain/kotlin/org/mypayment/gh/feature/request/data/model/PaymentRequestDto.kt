package org.mypayment.gh.feature.request.data.model

import com.mypayment.gh.core.network.model.PaginationDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaymentRequestDto(
    val id: Long,
    val token: String? = null,
    @SerialName("amount_fixed") val amount: String? = null,
    val currency: String = "EUR",
    @SerialName("is_amount_flexible") val isAmountFlexible: Int = 0,
    val description: String? = null,
    val status: String = "active",
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("payment_link") val paymentLink: String? = null,
    @SerialName("payout_account_id") val payoutAccountId: Int? = null,
    @SerialName("payout_account") val payoutAccount: PaymentRequestAccountDto? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class PaymentRequestAccountDto(
    val id: Long,
    @SerialName("account_number") val accountNumber: String,
    @SerialName("account_label") val accountLabel: String? = null,
    @SerialName("account_holder_name") val accountHolderName: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false,
    val provider: PaymentRequestProviderDto? = null
)

@Serializable
data class PaymentRequestProviderDto(
    val id: Int,
    val name: String,
    val type: String
)

@Serializable
data class PaymentRequestsResponse(
    val ok: Boolean? = null,
    @SerialName("payment_requests") val paymentRequests: List<PaymentRequestDto>? = null,
    val pagination: PaginationDto? = null
)

@Serializable
data class PaymentRequestResponse(
    val ok: Boolean? = null,
    val data: PaymentRequestDto? = null
)

@Serializable
data class CreatePaymentRequestBody(
    @SerialName("payout_account_id") val payoutAccountId: Int,
    val amount: Float? = null,
    @SerialName("payer_sets_amount") val payerSetsAmount: Boolean = false,
    val currency: String = "EUR",
    val description: String? = null,
    @SerialName("expires_in_hours") val expiresInHours: Int = 72
)

@Serializable
data class CreatePaymentRequestResponse(
    val ok: Boolean? = null,
    val id: Int? = null,
    @SerialName("payment_link") val paymentLink: String? = null,
    @SerialName("qr_code") val qrCode: String? = null
)
