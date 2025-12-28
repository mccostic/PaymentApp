package org.mypayment.gh.feature.auth.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.TokenRepository
import com.mypayment.gh.core.network.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class PhoneVerificationRepositoryImpl(
    private val api: PhoneVerificationApi,
    private val tokens: TokenRepository
) : PhoneVerificationRepository {
    override suspend fun sendVerificationCode(phoneNumber: String): ApiResult<SendVerificationCodeDomainModel> = safeApiCall(Dispatchers.IO) {
            val result = api.sendVerificationCode(phoneNumber = phoneNumber)
            tokens.save(result.requestId, result.phoneNumber)
            result
        }
}
