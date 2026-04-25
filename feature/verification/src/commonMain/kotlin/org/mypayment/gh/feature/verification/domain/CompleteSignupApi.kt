package org.mypayment.gh.feature.verification.domain

fun interface CompleteSignupApi {
    suspend fun completeSignup(
        signupTicket: String,
        firstName: String,
        lastName: String
    ): CompleteSignupResult
}

data class CompleteSignupResult(
    val accessToken: String,
    val phoneNumber: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val isVerified: Boolean? = false
)
