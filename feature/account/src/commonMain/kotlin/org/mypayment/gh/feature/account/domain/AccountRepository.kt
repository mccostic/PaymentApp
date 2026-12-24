package org.mypayment.gh.feature.account.domain

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.model.PaginatedResult
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType

interface AccountRepository {
    suspend fun getAccounts(page: Int = 1, perPage: Int = 20): ApiResult<PaginatedResult<Account>>
    suspend fun addAccount(
        providerId: Int,
        accountNumber: String,
        accountLabel: String?,
        accountHolderName: String?,
        isDefault: Boolean,
        providerName: String = "",
        providerType: AccountType = AccountType.BANK,
        providerCurrency: String = "",
        providerCountryCode: String = ""
    ): ApiResult<Account>
    /** An inactive account cannot receive money until it is reactivated. */
    suspend fun setAccountActive(id: Int, isActive: Boolean): ApiResult<Unit>
    suspend fun updateAccount(
        id: Int,
        isDefault: Boolean?,
        isActive: Boolean?,
        accountLabel: String?
    ): ApiResult<Account>
}
