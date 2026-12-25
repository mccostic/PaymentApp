package org.mypayment.gh.feature.verification.domain

data class VerificationResultDomainModel(
    val flow: VerificationFlow,
    val accessToken: String? = null,
    val signupTicket: String? = null,
    val phoneNumber: String? = null,
    val user: UserInfoDomainModel? = null
)

enum class VerificationFlow { LOGIN, SIGNUP }

data class UserInfoDomainModel(
    val id: String? = null,
    val phoneNumber: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val isVerified: Boolean? = false
)
