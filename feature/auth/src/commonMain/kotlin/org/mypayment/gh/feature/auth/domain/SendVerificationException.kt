package org.mypayment.gh.feature.auth.domain

import com.mypayment.gh.core.network.BusinessException

sealed class SendVerificationException(message: String? = null) : BusinessException(message.orEmpty()) {

    // Phone Number Errors
    data class InvalidPhoneNumber(override val message: String? = null) : SendVerificationException(message)
    data class PhoneNumberNotRegistered(override val message: String? = null) : SendVerificationException(message)

    // General Errors
    data class RateLimitExceeded(override val message: String? = null) : SendVerificationException(message)
    data class ServiceUnavailable(override val message: String? = null) : SendVerificationException(message)
    data class AccountSuspended(override val message: String? = null) : SendVerificationException(message)
}
