package org.mypayment.gh.feature.verification.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CompleteSignupResponse(
    val ok: Boolean? = null,
    val message: String? = null,
    val meta: CompleteSignupMeta? = null
)

@Serializable
data class CompleteSignupMeta(
    @SerialName("access_token") val accessToken: String? = null,
    val user: UserInfoResponse? = null
)
