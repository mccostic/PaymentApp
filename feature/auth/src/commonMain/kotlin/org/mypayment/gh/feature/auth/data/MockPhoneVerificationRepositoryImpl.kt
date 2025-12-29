package org.mypayment.gh.feature.auth.data

import com.mypayment.gh.core.mvi.util.AppConstants.HALF_A_SECOND
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.TokenRepository
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository

class MockPhoneVerificationRepositoryImpl(
    private val tokens: TokenRepository
) : PhoneVerificationRepository {

    private val mockApi = MockPhoneVerificationApiImpl()

    override suspend fun sendVerificationCode(phoneNumber: String) =
        try {
            delay(HALF_A_SECOND) // Simulate network delay

            val result = mockApi.sendVerificationCode(phoneNumber)

            // Save request ID and phone number
            tokens.save(result.requestId, result.phoneNumber)
            ApiResult.Success(result)
        } catch (e: Exception) {
            ApiResult.Error(
                com.mypayment.gh.core.network.AppException.Unknown(cause = e)
            )
        }

    // Expose for verification mock to access stored codes
    fun getMockApi(): MockPhoneVerificationApiImpl = mockApi
}
