package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.PaginationInfo
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class FakeAccountRepository : AccountRepository {

    private val _accounts = mutableListOf<Account>()
    var shouldReturnError = false
    var errorToReturn: AppException? = null
    var delayMillis: Long = 0

    init {
        _accounts.add(
            Account(
                id = 1,
                number = "1234567890",
                type = AccountType.MOBILE_MONEY,
                providerId = "1",
                providerName = "MTN Mobile Money",
                displayName = "MTN 7890"
            )
        )
    }

    override suspend fun getAccounts(page: Int, perPage: Int): ApiResult<PaginatedResult<Account>> {
        if (delayMillis > 0) delay(delayMillis)
        if (shouldReturnError) return ApiResult.Error(errorToReturn ?: AppException.Network())
        val paged = _accounts.drop((page - 1) * perPage).take(perPage)
        val totalPages = (_accounts.size + perPage - 1) / perPage
        return ApiResult.Success(
            PaginatedResult(
                data = paged,
                pagination = PaginationInfo(
                    page = page,
                    perPage = perPage,
                    total = _accounts.size,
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
        if (delayMillis > 0) delay(delayMillis)
        if (shouldReturnError) return ApiResult.Error(errorToReturn ?: AppException.Network())

        val resolvedName = getProviderName(providerId)
        val accountType = getProviderType(providerId)
        val newAccount = Account(
            id = Clock.System.now().toEpochMilliseconds(),
            number = accountNumber,
            type = accountType,
            providerId = providerId.toString(),
            providerName = resolvedName,
            displayName = "$resolvedName ${accountNumber.takeLast(4)}",
            isDefault = isDefault,
            currency = providerCurrency,
            accountHolderName = accountHolderName
        )

        _accounts.add(newAccount)
        return ApiResult.Success(newAccount)
    }

    override suspend fun setAccountActive(id: Int, isActive: Boolean): ApiResult<Unit> {
        val index = _accounts.indexOfFirst { it.id == id.toLong() }
        if (index >= 0) _accounts[index] = _accounts[index].copy(isActive = isActive)
        return ApiResult.Success(Unit)
    }

    override suspend fun updateAccount(
        id: Int,
        isDefault: Boolean?,
        isActive: Boolean?,
        accountLabel: String?
    ): ApiResult<Account> {
        if (shouldReturnError) return ApiResult.Error(errorToReturn ?: AppException.Network())
        val idx = _accounts.indexOfFirst { it.id == id.toLong() }
        if (idx < 0) return ApiResult.Error(AppException.NotFound())
        val updated = _accounts[idx].copy(
            isDefault = isDefault ?: _accounts[idx].isDefault,
            isActive = isActive ?: _accounts[idx].isActive,
            accountLabel = accountLabel ?: _accounts[idx].accountLabel
        )
        _accounts[idx] = updated
        return ApiResult.Success(updated)
    }

    fun reset() {
        _accounts.clear()
        shouldReturnError = false
        errorToReturn = null
        delayMillis = 0
    }

    fun getAccountCount() = _accounts.size

    private fun getProviderName(providerId: Int): String = when (providerId) {
        1 -> "MTN Mobile Money"
        2 -> "Telecel Cash"
        3 -> "AirtelTigo Money"
        4 -> "GCB Bank"
        5 -> "Zenith Bank"
        6 -> "Stanbic Bank"
        7 -> "Fidelity Bank"
        8 -> "Ecobank"
        else -> "Provider $providerId"
    }

    private fun getProviderType(providerId: Int): AccountType = when (providerId) {
        1, 2, 3 -> AccountType.MOBILE_MONEY
        else -> AccountType.BANK
    }
}
