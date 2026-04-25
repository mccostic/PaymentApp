package org.mypayment.gh.feature.account.domain

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.model.Account

interface AccountRepository {
    suspend fun getAccounts(): ApiResult<List<Account>>
    suspend fun addAccount(
        providerId: Int,
        accountNumber: String,
        accountLabel: String?,
        accountHolderName: String?,
        isDefault: Boolean
    ): ApiResult<Account>
    suspend fun updateAccount(
        id: Int,
        isDefault: Boolean?,
        isActive: Boolean?,
        accountLabel: String?
    ): ApiResult<Account>
}
