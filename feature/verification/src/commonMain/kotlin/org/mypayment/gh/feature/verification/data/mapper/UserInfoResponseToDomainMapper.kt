package org.mypayment.gh.feature.verification.data.mapper


import com.mypayment.gh.core.network.mapper.Mapper
import org.mypayment.gh.feature.verification.data.model.UserInfoResponse
import org.mypayment.gh.feature.verification.domain.UserInfoDomainModel

class UserInfoResponseToDomainMapper  : UserInfoResponseMapper {
    override fun map(input: UserInfoResponse): UserInfoDomainModel {
       return UserInfoDomainModel(
            id = input.id,
            phoneNumber = input.phoneNumber,
            hasAccounts = input.hasAccounts
        )
    }
}

interface UserInfoResponseMapper : Mapper<UserInfoResponse, UserInfoDomainModel>

