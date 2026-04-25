package org.mypayment.gh.feature.verification.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.TokenRepository
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.verification.domain.CompleteSignupRepository
import org.mypayment.gh.feature.verification.domain.CompleteSignupResult

class MockCompleteSignupRepository(
    private val tokens: TokenRepository
) : CompleteSignupRepository {

    override suspend fun completeSignup(
        signupTicket: String,
        firstName: String,
        lastName: String
    ): ApiResult<CompleteSignupResult> {
        delay(1000)
        val result = CompleteSignupResult(accessToken = "mock-access-token-new-user")
        tokens.save(result.accessToken, null)
        return ApiResult.Success(result)
    }
}
