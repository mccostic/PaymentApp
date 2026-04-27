package org.mypayment.gh.feature.account.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.model.PaginatedResult
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account

interface GetAccountsUseCase {
    suspend operator fun invoke(page: Int = 1, perPage: Int = 20): ApiResult<PaginatedResult<Account>>
}

class GetAccountsUseCaseImpl(
    private val repository: AccountRepository
) : GetAccountsUseCase {
    override suspend fun invoke(page: Int, perPage: Int): ApiResult<PaginatedResult<Account>> =
        repository.getAccounts(page, perPage)
}
