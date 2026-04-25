package org.mypayment.gh.feature.auth.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SendVerificationCodeResponse(
    val ok: Boolean? = null,
    val message: String? = null
)
