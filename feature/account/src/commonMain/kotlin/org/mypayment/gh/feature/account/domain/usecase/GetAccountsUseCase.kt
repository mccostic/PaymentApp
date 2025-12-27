package org.mypayment.gh.feature.account.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account

interface GetAccountsUseCase {
    suspend operator fun invoke(): ApiResult<List<Account>>
}

class GetAccountsUseCaseImpl(
    private val repository: AccountRepository
) : GetAccountsUseCase {
    override suspend fun invoke(): ApiResult<List<Account>> {
        return repository.getAccounts()
    }
}
