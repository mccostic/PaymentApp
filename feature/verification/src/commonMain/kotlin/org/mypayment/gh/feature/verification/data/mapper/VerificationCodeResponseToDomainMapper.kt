package org.mypayment.gh.feature.verification.data.mapper


import com.mypayment.gh.core.network.mapper.Mapper
import org.mypayment.gh.feature.verification.data.model.VerificationCodeResponse
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel

class VerificationCodeResponseToDomainMapper (private val mapper: UserInfoResponseMapper) : VerificationCodeResponseMapper {
    override fun map(input: VerificationCodeResponse): VerificationResultDomainModel =
        VerificationResultDomainModel(
            userId = input.userId,
            token = input.token,
            isNewUser = input.isNewUser,
            user = input.user?.let {
                mapper.map(input.user)
            }
        )
}

interface VerificationCodeResponseMapper : Mapper<VerificationCodeResponse, VerificationResultDomainModel>

