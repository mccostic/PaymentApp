package org.mypayment.gh.feature.auth.domain

import com.mypayment.gh.core.network.ApiResult


fun interface PhoneVerificationRepository {
    suspend fun sendVerificationCode(phoneNumber: String): ApiResult<SendVerificationCodeDomainModel?>
}
