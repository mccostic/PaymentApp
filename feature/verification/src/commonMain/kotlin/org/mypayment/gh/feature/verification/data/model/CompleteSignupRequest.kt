package org.mypayment.gh.feature.verification.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CompleteSignupRequest(
    @SerialName("signup_ticket") val signupTicket: String,
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String
)
