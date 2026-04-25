package org.mypayment.gh.feature.verification.domain

import com.mypayment.gh.core.network.ApiResult

class CompleteSignupUseCaseImpl(
    private val repo: CompleteSignupRepository
) : CompleteSignupUseCase {
    override suspend fun invoke(
        signupTicket: String,
        firstName: String,
        lastName: String
    ): ApiResult<CompleteSignupResult> = repo.completeSignup(signupTicket, firstName, lastName)
}

interface CompleteSignupUseCase {
    suspend fun invoke(
        signupTicket: String,
        firstName: String,
        lastName: String
    ): ApiResult<CompleteSignupResult>
}
