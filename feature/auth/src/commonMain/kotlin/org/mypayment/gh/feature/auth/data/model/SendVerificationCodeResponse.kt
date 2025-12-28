package org.mypayment.gh.feature.auth.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SendVerificationCodeResponse(
    val requestId: String,
    val phoneNumber: String
)
