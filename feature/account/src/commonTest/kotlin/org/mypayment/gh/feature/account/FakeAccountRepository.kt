package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import kotlin.time.Clock

class FakeAccountRepository : AccountRepository {

    // Test data storage
    private val _accounts = mutableListOf<Account>()

    // Control test behavior
    var shouldReturnError = false
    var errorToReturn: AppException? = null
    var delayMillis: Long = 0

    init {
        // Add some default test data
        _accounts.add(
            Account(
                id = 1,
                number = "1234567890",
                type = AccountType.MOBILE_MONEY,
                providerId = "mtn",
                providerName = "MTN Mobile Money",
                displayName = "MTN 7890"
            )
        )
    }

    override suspend fun getAccounts(): ApiResult<List<Account>> {
        if (delayMillis > 0) {
            delay(delayMillis)
        }

        return if (shouldReturnError) {
            ApiResult.Error(errorToReturn ?: AppException.Network())
        } else {
            ApiResult.Success(_accounts.toList())
        }
    }

    override suspend fun addAccount(
        accountType: AccountType,
        providerId: String,
        accountNumber: String
    ): ApiResult<Account> {
        if (delayMillis > 0) {
            delay(delayMillis)
        }

        if (shouldReturnError) {
            return ApiResult.Error(errorToReturn ?: AppException.Network())
        }

        val newAccount = Account(
            id = Clock.System.now().toEpochMilliseconds(),
            number = accountNumber,
            type = accountType,
            providerId = providerId,
            providerName = getProviderName(providerId),
            displayName = "${getProviderName(providerId)} ${accountNumber.takeLast(4)}"
        )

        _accounts.add(newAccount)
        return ApiResult.Success(newAccount)
    }

    override suspend fun deleteAccount(accountId: Long): ApiResult<Unit> {
        if (shouldReturnError) {
            return ApiResult.Error(errorToReturn ?: AppException.Network())
        }

        _accounts.removeAll { it.id == accountId }
        return ApiResult.Success(Unit)
    }

    // Test helpers
    fun reset() {
        _accounts.clear()
        shouldReturnError = false
        errorToReturn = null
        delayMillis = 0
    }

    fun getAccountCount() = _accounts.size

    private fun getProviderName(providerId: String): String = when (providerId) {
        "mtn" -> "MTN Mobile Money"
        "telecel" -> "Telecel Cash"
        "airteltigo" -> "AirtelTigo Money"
        "gcb" -> "GCB Bank"
        "zenith" -> "Zenith Bank"
        "cal" -> "CAL Bank"
        "stanbic" -> "Stanbic Bank"
        "fidelity" -> "Fidelity Bank"
        "ecobank" -> "Ecobank Ghana"
        else -> providerId
    }
}
