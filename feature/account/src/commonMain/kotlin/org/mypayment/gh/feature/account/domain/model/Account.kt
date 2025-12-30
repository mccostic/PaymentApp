package org.mypayment.gh.feature.account.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Account(
    val id: Long,
    val number: String,
    val type: AccountType,
    val providerId: String,
    val providerName: String,
    val displayName: String
)

@Serializable
enum class AccountType {
    BANK, MOBILE_MONEY
}
