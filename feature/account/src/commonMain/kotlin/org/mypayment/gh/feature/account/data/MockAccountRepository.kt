package org.mypayment.gh.feature.account.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.PaginationInfo
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class MockAccountRepository : AccountRepository {
    private val accounts = mutableListOf(
        Account(
            id = 1,
            number = "1234567890",
            type = AccountType.MOBILE_MONEY,
            providerId = "1",
            providerName = "MTN Mobile Money",
            displayName = "MTN 7890"
        ),
        Account(
            id = 2,
            number = "0987654321",
            type = AccountType.BANK,
            providerId = "4",
            providerName = "GCB Bank",
            displayName = "GCB 4321"
        )
    )

    override suspend fun getAccounts(page: Int, perPage: Int): ApiResult<PaginatedResult<Account>> {
        val paged = accounts.drop((page - 1) * perPage).take(perPage)
        val totalPages = (accounts.size + perPage - 1) / perPage
        return ApiResult.Success(
            PaginatedResult(
                data = paged,
                pagination = PaginationInfo(
                    page = page,
                    perPage = perPage,
                    total = accounts.size,
                    totalPages = totalPages,
                    hasNext = page < totalPages,
                    hasPrev = page > 1
                )
            )
        )
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun addAccount(
        providerId: Int,
        accountNumber: String,
        accountLabel: String?,
        accountHolderName: String?,
        isDefault: Boolean,
        providerName: String,
        providerType: AccountType,
        providerCurrency: String,
        providerCountryCode: String
    ): ApiResult<Account> {
        val last4 = accountNumber.takeLast(4)
        val account = Account(
            id = Clock.System.now().toEpochMilliseconds(),
            number = last4,
            type = providerType,
            providerId = providerId.toString(),
            providerName = providerName.ifBlank { "Provider $providerId" },
            displayName = accountLabel ?: "${providerName.ifBlank { "Account" }} $last4",
            isDefault = isDefault,
            currency = providerCurrency,
            accountHolderName = accountHolderName
        )
        accounts.add(account)
        return ApiResult.Success(account)
    }

    override suspend fun setAccountActive(id: Int, isActive: Boolean): ApiResult<Unit> {
        val index = accounts.indexOfFirst { it.id == id.toLong() }
        if (index >= 0) accounts[index] = accounts[index].copy(isActive = isActive)
        return ApiResult.Success(Unit)
    }

    override suspend fun updateAccount(
        id: Int,
        isDefault: Boolean?,
        isActive: Boolean?,
        accountLabel: String?
    ): ApiResult<Account> {
        val idx = accounts.indexOfFirst { it.id == id.toLong() }
        if (idx < 0) return ApiResult.Error(com.mypayment.gh.core.network.AppException.NotFound())
        val updated = accounts[idx].copy(
            isDefault = isDefault ?: accounts[idx].isDefault,
            isActive = isActive ?: accounts[idx].isActive,
            accountLabel = accountLabel ?: accounts[idx].accountLabel
        )
        accounts[idx] = updated
        return ApiResult.Success(updated)
    }
}
