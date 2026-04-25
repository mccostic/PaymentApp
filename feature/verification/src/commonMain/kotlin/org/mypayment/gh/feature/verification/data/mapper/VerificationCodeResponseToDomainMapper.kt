package org.mypayment.gh.feature.verification.data.mapper

import com.mypayment.gh.core.network.mapper.Mapper
import org.mypayment.gh.feature.verification.data.model.VerificationCodeResponse
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel

class VerificationCodeResponseToDomainMapper : VerificationCodeResponseMapper {
    override fun map(input: VerificationCodeResponse): VerificationResultDomainModel {
        val meta = input.meta
        val flow = if (meta?.flow == "signup") VerificationFlow.SIGNUP else VerificationFlow.LOGIN
        return VerificationResultDomainModel(
            flow = flow,
            accessToken = meta?.accessToken,
            signupTicket = meta?.signupTicket,
            phoneNumber = meta?.user?.phoneNumber
        )
    }
}

interface VerificationCodeResponseMapper : Mapper<VerificationCodeResponse, VerificationResultDomainModel>
