package org.mypayment.gh.feature.verification.domain

import com.mypayment.gh.core.network.ApiResult


fun interface VerificationCodeRepository {
    suspend fun verifyCode(phoneNumber: String, code: String, requestId: String): ApiResult<VerificationResultDomainModel?>
}
