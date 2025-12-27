package org.mypayment.gh.feature.auth.domain

import com.mypayment.gh.core.network.ApiResult

class SendVerificationCodeImpl(
    private val repo: PhoneVerificationRepository
) : SendVerificationCodeUseCase {
    override suspend operator fun invoke(phoneNumber: String): ApiResult<SendVerificationCodeDomainModel?> =
        repo.sendVerificationCode(phoneNumber=phoneNumber)
}

/**
 * Use Case - Send Verification Code
 */

fun interface SendVerificationCodeUseCase {
    suspend operator fun invoke(phoneNumber: String): ApiResult<SendVerificationCodeDomainModel?>
}



