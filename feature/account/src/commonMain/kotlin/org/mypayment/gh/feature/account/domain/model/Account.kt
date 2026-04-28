package org.mypayment.gh.feature.account.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Account(
    val id: Long,
    val number: String,
    val type: AccountType,
    val providerId: String,
    val providerName: String,
    val displayName: String,
    val isDefault: Boolean = false,
    val isActive: Boolean = true,
    val currency: String = "",
    val currencySymbol: String = "",
    val countryCode: String = "",
    val accountLabel: String? = null,
    val accountHolderName: String? = null,
    val lastTransactionAt: String? = null
)

@Serializable
enum class AccountType {
    BANK, MOBILE_MONEY
}
