package org.mypayment.gh.feature.account.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProviderDto(
    val id: Int,
    val name: String,
    val type: String,
    val code: String? = null,
    @SerialName("country_code") val countryCode: String? = null,
    val currency: String? = null
)

@Serializable
data class ProvidersResponse(
    val ok: Boolean? = null,
    val providers: List<ProviderDto>? = null
)
