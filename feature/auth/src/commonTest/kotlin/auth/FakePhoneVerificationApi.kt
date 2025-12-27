package auth

import com.mypayment.gh.core.network.TokenRepository
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class FakePhoneVerificationApi : PhoneVerificationApi {
    var response: SendVerificationCodeDomainModel =
        SendVerificationCodeDomainModel(phoneNumber = "0241234567", requestId = "req-123")

    override suspend fun sendVerificationCode(
        phoneNumber: String
    ): SendVerificationCodeDomainModel = response
}

class FakeTokenRepository : TokenRepository {
    var savedPhone: String? = null
    var savedRequestId: String? = null


    override suspend fun access(): String? {
        return savedRequestId
    }

    override suspend fun refresh(): String? {
       return savedPhone
    }

    override suspend fun save(access: String?, refresh: String?) {
        savedRequestId = access
        savedPhone = refresh
    }

    override suspend fun clear() {
        TODO("Not yet implemented")
    }

    override fun isAuthenticated(): Boolean {
        TODO("Not yet implemented")
    }
}
