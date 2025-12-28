package org.mypayment.gh.feature.account.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType

interface AddAccountUseCase {
    suspend operator fun invoke(
        accountType: AccountType,
        providerId: String,
        accountNumber: String
    ): ApiResult<Account>
}

class AddAccountUseCaseImpl(
    private val repository: AccountRepository
) : AddAccountUseCase {
    override suspend fun invoke(
        accountType: AccountType,
        providerId: String,
        accountNumber: String
    ): ApiResult<Account> {
        return repository.addAccount(accountType, providerId, accountNumber)
    }
}
