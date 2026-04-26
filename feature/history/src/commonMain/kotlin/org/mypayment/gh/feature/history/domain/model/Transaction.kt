package org.mypayment.gh.feature.history.domain.model

data class Transaction(
    val id: Long,
    val amount: String,
    val description: String,
    val status: TransactionStatus,
    val date: Long,
    val accountName: String,
    val allowPayerAmount: Boolean = false,
    val currency: String = "EUR"
)

enum class TransactionStatus {
    PENDING, PAID, CANCELLED, EXPIRED
}
