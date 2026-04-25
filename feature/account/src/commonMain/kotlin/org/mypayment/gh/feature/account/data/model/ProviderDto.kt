package org.mypayment.gh.feature.account.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ProviderDto(
    val id: Int,
    val name: String,
    val type: String
)

@Serializable
data class ProvidersResponse(
    val ok: Boolean? = null,
    val data: List<ProviderDto>? = null
)
