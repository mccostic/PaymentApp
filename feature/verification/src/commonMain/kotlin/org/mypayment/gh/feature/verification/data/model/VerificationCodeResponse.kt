package org.mypayment.gh.feature.verification.data.model

import kotlinx.serialization.Serializable

@Serializable
data class VerificationCodeResponse(
    val userId: String? = null,
    val token: String? = null,
    val isNewUser: Boolean? = null,
    val user: UserInfoResponse? = null
)

@Serializable
data class UserInfoResponse(
    val id: String? = null,
    val phoneNumber: String? = null,
    val hasAccounts: Boolean? = null
)
