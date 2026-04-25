package org.mypayment.gh.feature.verification.domain

import com.mypayment.gh.core.network.ApiResult

fun interface CompleteSignupRepository {
    suspend fun completeSignup(
        signupTicket: String,
        firstName: String,
        lastName: String
    ): ApiResult<CompleteSignupResult>
}
