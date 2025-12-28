package org.mypayment.gh.feature.verification.domain

/**
 * Domain Model - Verification Result
 */
data class VerificationResultDomainModel(
    val userId: String? = null,
    val token: String? = null,
    val isNewUser: Boolean? = null,
    val phoneNumber: String? = null,
    val user: UserInfoDomainModel? = null
)

data class UserInfoDomainModel(
    val id: String? = null,
    val phoneNumber: String? = null,
    val hasAccounts: Boolean? = null
)
