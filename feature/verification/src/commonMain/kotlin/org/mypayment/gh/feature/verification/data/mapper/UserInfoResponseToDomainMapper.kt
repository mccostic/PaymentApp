package org.mypayment.gh.feature.verification.data.mapper

import com.mypayment.gh.core.network.mapper.Mapper
import org.mypayment.gh.feature.verification.data.model.UserInfoResponse
import org.mypayment.gh.feature.verification.domain.UserInfoDomainModel

class UserInfoResponseToDomainMapper : UserInfoResponseMapper {
    override fun map(input: UserInfoResponse) = UserInfoDomainModel(
        id = input.id?.toString(),
        phoneNumber = input.phone,
        firstName = input.firstName,
        lastName = input.lastName,
        isVerified = input.isVerified == 1
    )
}

interface UserInfoResponseMapper : Mapper<UserInfoResponse, UserInfoDomainModel>
