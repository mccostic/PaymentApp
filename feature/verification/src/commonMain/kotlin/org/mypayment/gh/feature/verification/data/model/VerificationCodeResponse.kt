package org.mypayment.gh.feature.verification.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerificationCodeResponse(
    val ok: Boolean? = null,
    val message: String? = null,
    val meta: VerificationMeta? = null
)

@Serializable
data class VerificationMeta(
    val flow: String? = null,           // "login" or "signup"
    @SerialName("access_token")
    val accessToken: String? = null,
    @SerialName("signup_ticket")
    val signupTicket: String? = null,
    val user: UserInfoResponse? = null
)

@Serializable
data class UserInfoResponse(
    val id: String? = null,
    @SerialName("phone")
    val phoneNumber: String? = null
)
