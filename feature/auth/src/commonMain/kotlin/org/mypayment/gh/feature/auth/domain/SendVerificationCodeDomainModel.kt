package org.mypayment.gh.feature.auth.domain

data class SendVerificationCodeDomainModel(
    val phoneNumber: String,
    val message: String? = null
)
