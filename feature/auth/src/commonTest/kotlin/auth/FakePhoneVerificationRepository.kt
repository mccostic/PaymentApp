package auth

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class FakePhoneVerificationRepository : PhoneVerificationRepository {

    var result: ApiResult<SendVerificationCodeDomainModel> =
        ApiResult.Success(SendVerificationCodeDomainModel(phoneNumber = "0241234567"))

    override suspend fun sendVerificationCode(
        phoneNumber: String
    ): ApiResult<SendVerificationCodeDomainModel> = result
}
