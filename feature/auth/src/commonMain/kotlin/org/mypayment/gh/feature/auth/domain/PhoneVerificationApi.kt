package org.mypayment.gh.feature.auth.domain


fun interface PhoneVerificationApi {
    suspend fun sendVerificationCode(phoneNumber: String): SendVerificationCodeDomainModel
}
