package auth

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class FakePhoneVerificationRepository : PhoneVerificationRepository {

    var result: ApiResult<SendVerificationCodeDomainModel?> =
        ApiResult.Success(null)

    override suspend fun sendVerificationCode(
        phoneNumber: String
    ): ApiResult<SendVerificationCodeDomainModel?> {
        return result
    }
}


