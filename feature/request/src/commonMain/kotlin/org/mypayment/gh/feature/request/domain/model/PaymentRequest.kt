package org.mypayment.gh.feature.request.domain.model

import org.mypayment.gh.feature.account.domain.model.Account

data class PaymentRequest(
    val id: String,
    val amount: String,
    val allowPayerAmount: Boolean,
    val description: String,
    val account: Account,
    val paymentLink: String,
    val status: PaymentRequestStatus = PaymentRequestStatus.PENDING
)

enum class PaymentRequestStatus {
    PENDING, PAID, EXPIRED, CANCELLED
}
