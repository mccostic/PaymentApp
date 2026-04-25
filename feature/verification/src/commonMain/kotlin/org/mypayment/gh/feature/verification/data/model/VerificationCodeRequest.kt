package org.mypayment.gh.feature.verification.data.model

import kotlinx.serialization.Serializable

@Serializable
data class VerificationCodeRequest(
    val phone: String,
    val code: String
)
