package org.mypayment.gh.feature.account.domain.model

data class Provider(
    val id: Int,
    val name: String,
    val type: ProviderType,
    val currency: String = ""
)

enum class ProviderType { BANK, MOBILE_MONEY }
