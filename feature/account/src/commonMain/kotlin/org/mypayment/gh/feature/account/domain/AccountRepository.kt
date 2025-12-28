package org.mypayment.gh.feature.account.domain

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType

interface AccountRepository {
    suspend fun getAccounts(): ApiResult<List<Account>>
    suspend fun addAccount(
        accountType: AccountType,
        providerId: String,
        accountNumber: String
    ): ApiResult<Account>
    suspend fun deleteAccount(accountId: Long): ApiResult<Unit>
}
