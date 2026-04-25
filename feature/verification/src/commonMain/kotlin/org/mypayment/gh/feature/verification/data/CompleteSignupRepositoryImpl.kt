package org.mypayment.gh.feature.verification.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.TokenRepository
import com.mypayment.gh.core.network.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.mypayment.gh.feature.verification.domain.CompleteSignupApi
import org.mypayment.gh.feature.verification.domain.CompleteSignupRepository
import org.mypayment.gh.feature.verification.domain.CompleteSignupResult

class CompleteSignupRepositoryImpl(
    private val api: CompleteSignupApi,
    private val tokens: TokenRepository
) : CompleteSignupRepository {

    override suspend fun completeSignup(
        signupTicket: String,
        firstName: String,
        lastName: String
    ): ApiResult<CompleteSignupResult> = safeApiCall(Dispatchers.IO) {
        val result = api.completeSignup(signupTicket, firstName, lastName)
        tokens.save(result.accessToken, null)
        result
    }
}
