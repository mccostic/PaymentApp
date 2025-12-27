package org.mypayment.gh.feature.auth.data.mapper


import com.mypayment.gh.core.network.mapper.Mapper
import org.mypayment.gh.feature.auth.data.model.SendVerificationCodeResponse
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class SendVerificationCodeResponseToDomainMapper : SendVerificationCodeResponseMapper {
    override fun map(input: SendVerificationCodeResponse): SendVerificationCodeDomainModel =
        SendVerificationCodeDomainModel(
            phoneNumber = input.phoneNumber,
            requestId = input.requestId
        )
}

interface SendVerificationCodeResponseMapper : Mapper<SendVerificationCodeResponse, SendVerificationCodeDomainModel>

