package org.mypayment.gh.feature.verification.domain

import com.mypayment.gh.core.network.ApiResult

class VerifyCodeUseCaseImpl(
    private val repo: VerificationCodeRepository
) : VerifyCodeUseCase {
    override suspend operator fun invoke(phoneNumber: String, code: String, requestId: String): ApiResult<VerificationResultDomainModel?> =
        repo.verifyCode(phoneNumber = phoneNumber, code = code, requestId = requestId)
}

/**
 * Use Case - Verify Code
 */
interface VerifyCodeUseCase {
    suspend operator fun invoke(
        phoneNumber: String,
        code: String,
        requestId: String
    ): ApiResult<VerificationResultDomainModel?>
}
