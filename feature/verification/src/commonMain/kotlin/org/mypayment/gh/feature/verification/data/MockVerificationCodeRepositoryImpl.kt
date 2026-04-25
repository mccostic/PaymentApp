package org.mypayment.gh.feature.verification.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.TokenRepository
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationCodeRepository
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel

class MockVerificationCodeRepositoryImpl(
    private val tokens: TokenRepository,
    private val mockApi: VerificationCodeApi
) : VerificationCodeRepository {

    override suspend fun verifyCode(
        phoneNumber: String,
        code: String,
        requestId: String
    ): ApiResult<VerificationResultDomainModel> = try {
        val result = mockApi.verifyCode(phoneNumber, code, requestId)
        if (result.flow == VerificationFlow.LOGIN && result.accessToken != null) {
            tokens.save(result.accessToken, null)
        }
        ApiResult.Success(result)
    } catch (e: Exception) {
        ApiResult.Error(AppException.Unknown(message = e.message, cause = e))
    }
}
