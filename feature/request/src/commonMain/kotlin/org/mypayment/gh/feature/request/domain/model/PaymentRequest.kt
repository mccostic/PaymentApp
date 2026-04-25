package org.mypayment.gh.feature.request.domain.model

import org.mypayment.gh.feature.account.domain.model.Account

data class PaymentRequest(
    val id: String,
    val amount: String?,
    val currency: String = "EUR",
    val allowPayerAmount: Boolean,
    val description: String?,
    val account: Account,
    val paymentLink: String,
    val token: String,
    val status: PaymentRequestStatus = PaymentRequestStatus.PENDING,
    val expiresInHours: Int = 72,
    val createdAt: Long = 0L
)

enum class PaymentRequestStatus {
    PENDING, PAID, EXPIRED, CANCELLED
}
