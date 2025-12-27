package org.mypayment.gh.feature.verification.domain

import com.mypayment.gh.core.network.BusinessException

sealed class VerificationException(message: String? = null) : BusinessException(message.orEmpty()) {

    // Verification Code Errors
    data class InvalidVerificationCode(
        override val message: String? = null,
        val attemptsRemaining: Int? = null
    ) : VerificationException(message)

    data class VerificationCodeExpired(override val message: String? = null) : VerificationException(message)
    data class TooManyAttempts(override val message: String? = null) : VerificationException(message)

    // General Errors
    data class RateLimitExceeded(override val message: String? = null) : VerificationException(message)
    data class ServiceUnavailable(override val message: String? = null) : VerificationException(message)
    data class AccountSuspended(override val message: String? = null) : VerificationException(message)
}
