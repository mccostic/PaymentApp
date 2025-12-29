package org.mypayment.gh.feature.account.data

import com.mypayment.gh.core.mvi.util.AppConstants.FOUR
import com.mypayment.gh.core.mvi.util.AppConstants.HALF_A_SECOND
import com.mypayment.gh.core.mvi.util.AppConstants.ONE_SECOND
import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class MockAccountRepository : AccountRepository {
    private val accounts = mutableListOf<Account>(
        Account(
            id = 1,
            number = "1234567890",
            type = AccountType.MOBILE_MONEY,
            providerId = "mtn",
            providerName = "MTN Mobile Money",
            displayName = "MTN 7890"
        ),
        Account(
            id = 2,
            number = "0987654321",
            type = AccountType.BANK,
            providerId = "gcb",
            providerName = "GCB Bank",
            displayName = "GCB 4321"
        )
    )

    override suspend fun getAccounts(): ApiResult<List<Account>> {
        kotlinx.coroutines.delay(HALF_A_SECOND) // Simulate network delay
        return ApiResult.Success(accounts.toList())
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun addAccount(
        accountType: AccountType,
        providerId: String,
        accountNumber: String
    ): ApiResult<Account> {
        kotlinx.coroutines.delay(ONE_SECOND) // Simulate network delay

        val providerName = getProviderName(providerId)
        val newAccount = Account(
            id =  Clock.System.now().toEpochMilliseconds(),
            number = accountNumber,
            type = accountType,
            providerId = providerId,
            providerName = providerName,
            displayName = "$providerName ${accountNumber.takeLast(FOUR)}"
        )

        accounts.add(newAccount)
        return ApiResult.Success(newAccount)
    }

    override suspend fun deleteAccount(accountId: Long): ApiResult<Unit> {
        accounts.removeAll { it.id == accountId }
        return ApiResult.Success(Unit)
    }

    private fun getProviderName(providerId: String) = when (providerId) {
        "mtn" -> "MTN"
        "telecel" -> "TEL"
        "airteltigo" -> "AIRTEL"
        "gcb" -> "GCB"
        "zenith" -> "ZEN"
        "cal" -> "CAL"
        "stanbic" -> "STAN"
        "fidelity" -> "FID"
        "ecobank" -> "ECO"
        else -> providerId
    }

    @Suppress("unused")
    private fun getProviderNameOld(providerId: String) = when (providerId) {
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
