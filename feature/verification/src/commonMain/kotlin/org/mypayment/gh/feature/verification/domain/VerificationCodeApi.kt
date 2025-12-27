package org.mypayment.gh.feature.verification.domain


fun interface VerificationCodeApi {
    suspend fun verifyCode(phoneNumber: String, code: String, requestId: String): VerificationResultDomainModel
}
