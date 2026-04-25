package org.mypayment.gh.feature.auth.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository

class MockPhoneVerificationRepositoryImpl(
    private val mockApi: PhoneVerificationApi
) : PhoneVerificationRepository {

    override suspend fun sendVerificationCode(phoneNumber: String) =
        try {
            ApiResult.Success(mockApi.sendVerificationCode(phoneNumber))
        } catch (e: Exception) {
            ApiResult.Error(AppException.Unknown(cause = e))
        }
}
