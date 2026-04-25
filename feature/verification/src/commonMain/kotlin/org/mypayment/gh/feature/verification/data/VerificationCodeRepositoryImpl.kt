package org.mypayment.gh.feature.verification.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.TokenRepository
import com.mypayment.gh.core.network.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationCodeRepository
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel

class VerificationCodeRepositoryImpl(
    private val api: VerificationCodeApi,
    private val tokens: TokenRepository
) : VerificationCodeRepository {
    override suspend fun verifyCode(
        phoneNumber: String,
        code: String,
        requestId: String
    ): ApiResult<VerificationResultDomainModel> = safeApiCall(Dispatchers.IO) {
        val result = api.verifyCode(phoneNumber = phoneNumber, code = code, requestId = requestId)
        if (result.flow == VerificationFlow.LOGIN && result.accessToken != null) {
            tokens.save(result.accessToken, null)
        }
        result
    }
}
