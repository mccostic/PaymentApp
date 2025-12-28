package org.mypayment.gh.feature.auth.domain

data class SendVerificationCodeDomainModel(
    val requestId: String?,
    val phoneNumber: String?,
    val expiresIn: Int? = null,
    val message: String? = null
)
