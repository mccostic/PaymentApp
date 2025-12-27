package org.mypayment.gh.feature.verification.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.TokenRepository
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.auth.data.MockPhoneVerificationApiImpl
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationCodeRepository
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel

class MockVerificationCodeRepositoryImpl(
    private val tokens: TokenRepository,
    private val mockPhoneApi: VerificationCodeApi
) : VerificationCodeRepository {


    override suspend fun verifyCode(
        phoneNumber: String,
        code: String,
        requestId: String
    ): ApiResult<VerificationResultDomainModel?> {
        return try {
            delay(500) // Simulate network delay

            val result = mockPhoneApi.verifyCode(phoneNumber, code, requestId)

            // Save authentication token
            tokens.save(result.token, result.userId)

            println("✅ MOCK: User authenticated: ${result.userId}")

            ApiResult.Success(result)
        } catch (e: IllegalArgumentException) {
            // Invalid code or other validation error
            ApiResult.Error(
                com.mypayment.gh.core.network.AppException.Unknown(
                    message = e.message ?: "Verification failed",
                    cause = e
                )
            )
        } catch (e: Exception) {
            ApiResult.Error(
                com.mypayment.gh.core.network.AppException.Unknown(cause = e)
            )
        }
    }
}