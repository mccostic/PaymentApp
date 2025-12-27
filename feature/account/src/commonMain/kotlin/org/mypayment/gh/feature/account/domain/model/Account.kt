package org.mypayment.gh.feature.account.domain.model

data class Account(
    val id: Long,
    val number: String,
    val type: AccountType,
    val providerId: String,
    val providerName: String,
    val displayName: String
)
enum class AccountType {
    BANK, MOBILE_MONEY
}
