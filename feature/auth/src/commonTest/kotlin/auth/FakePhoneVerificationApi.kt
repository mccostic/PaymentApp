package auth

import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class FakePhoneVerificationApi : PhoneVerificationApi {
    var response: SendVerificationCodeDomainModel =
        SendVerificationCodeDomainModel(phoneNumber = "0241234567", message = "OTP sent")

    override suspend fun sendVerificationCode(
        phoneNumber: String
    ): SendVerificationCodeDomainModel = response
}
