package org.mypayment.gh.feature.verification.data.model

import kotlinx.serialization.Serializable

@Serializable
data class VerificationCodeRequest(
    val phoneNumber: String,
    val requestId: String,
    val code: String
)
