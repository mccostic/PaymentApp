package auth

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase

class FakeSendVerificationCodeUseCase : SendVerificationCodeUseCase {

    var result: ApiResult<SendVerificationCodeDomainModel?> =
        ApiResult.Success(
            SendVerificationCodeDomainModel(
                phoneNumber = "0241234567",
                requestId = "req-123"
            )
        )

    override suspend fun invoke(
        phoneNumber: String
    ): ApiResult<SendVerificationCodeDomainModel?> {
        return result
    }
}
