package org.mypayment.gh.feature.verification.data.mapper

import com.mypayment.gh.core.network.mapper.Mapper
import org.mypayment.gh.feature.verification.data.model.VerificationCodeResponse
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel

class VerificationCodeResponseToDomainMapper(val userInfoResponseToDomainMapper: UserInfoResponseMapper) : VerificationCodeResponseMapper {
    override fun map(input: VerificationCodeResponse): VerificationResultDomainModel {

        val flow = if (input.flow == "signup") VerificationFlow.SIGNUP else VerificationFlow.LOGIN
        return VerificationResultDomainModel(
            flow = flow,
            accessToken = input.accessToken,
            signupTicket = input.signupTicket,
            user = input.user?.let {
                userInfoResponseToDomainMapper.map(input = input.user)
            }
        )
    }
}

interface VerificationCodeResponseMapper : Mapper<VerificationCodeResponse, VerificationResultDomainModel>
