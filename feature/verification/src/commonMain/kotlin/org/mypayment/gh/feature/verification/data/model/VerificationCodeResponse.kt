package org.mypayment.gh.feature.verification.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.mypayment.gh.feature.verification.presentation.CompleteSignupIntent

@Serializable
data class VerificationCodeResponse(
    val ok: Boolean? = null,
    val message: String? = null,
    val flow: String? = null,
    @SerialName("signup_ticket")
    val signupTicket: String? = null,
    @SerialName("access_token")
    val accessToken: String? = null,
    @SerialName("user")
    val user: UserInfoResponse? = null,
)

@Serializable
data class UserInfoResponse(
    val id: String? = null,
    @SerialName("phone")
    val phoneNumber: String? = null,
    @SerialName("first_name")
    val firstName: String? = null,
    @SerialName("last_name")
    val lastName: String? = null,
    @SerialName("is_verified")
    val isVerified: Int? = null,
)
