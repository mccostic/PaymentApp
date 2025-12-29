package org.mypayment.gh.feature.auth.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SendVerificationCodeRequest(
    val phoneNumber: String
)
