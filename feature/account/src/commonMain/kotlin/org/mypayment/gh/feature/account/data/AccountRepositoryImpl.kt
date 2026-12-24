package org.mypayment.gh.feature.account.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.defaultPagination
import com.mypayment.gh.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.mypayment.gh.feature.account.data.model.AccountDto
import org.mypayment.gh.feature.account.data.model.AccountResponse
import org.mypayment.gh.feature.account.data.model.AccountsResponse
import org.mypayment.gh.feature.account.data.model.AddAccountResponse
import org.mypayment.gh.feature.account.data.model.CreateAccountRequest
import org.mypayment.gh.feature.account.data.model.UpdateAccountRequest
import com.mypayment.gh.core.designsystem.util.currencySymbol
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType

class AccountRepositoryImpl(
    private val http: HttpClient,
    private val base: String
) : AccountRepository {

    override suspend fun getAccounts(page: Int, perPage: Int): ApiResult<PaginatedResult<Account>> =
        safeApiCall(Dispatchers.IO) {
            val response: AccountsResponse = http.get("$base/api/accounts") {
                url {
                    parameters.append("page", page.toString())
                    parameters.append("per_page", perPage.toString())
                }
            }.body()
            PaginatedResult(
                data = response.accounts.orEmpty().map { it.toDomain() }.filter { it.isActive },
                pagination = response.pagination?.toInfo() ?: defaultPagination(page)
            )
        }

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
    ): ApiResult<Account> = safeApiCall(Dispatchers.IO) {
        val response: AddAccountResponse = http.post("$base/api/accounts") {
            contentType(ContentType.Application.Json)
            setBody(CreateAccountRequest(
                providerId = providerId,
                accountNumber = accountNumber,
                accountLabel = accountLabel,
                accountHolderName = accountHolderName,
                isDefault = isDefault
            ))
        }.body()
        val id = response.id?.toLong() ?: error("No account ID in response")
        val last4 = accountNumber.takeLast(4)
        Account(
            id = id,
            number = last4,
            type = providerType,
            providerId = providerId.toString(),
            providerName = providerName,
            displayName = "$providerName $last4",
            isDefault = isDefault,
            currency = providerCurrency,
            currencySymbol = currencySymbol(providerCurrency),
            countryCode = providerCountryCode,
            accountLabel = accountLabel,
            accountHolderName = accountHolderName
        )
    }

    // The response body is not read: a successful status is all that is needed.
    override suspend fun deactivateAccount(id: Int): ApiResult<Unit> = safeApiCall(Dispatchers.IO) {
        http.patch("$base/api/accounts/$id") {
            contentType(ContentType.Application.Json)
            setBody(UpdateAccountRequest(isActive = false))
        }
        Unit
    }

    override suspend fun updateAccount(
        id: Int,
        isDefault: Boolean?,
        isActive: Boolean?,
        accountLabel: String?
    ): ApiResult<Account> = safeApiCall(Dispatchers.IO) {
        val response: AccountResponse = http.patch("$base/api/accounts/$id") {
            contentType(ContentType.Application.Json)
            setBody(UpdateAccountRequest(isDefault = isDefault, isActive = isActive, accountLabel = accountLabel))
        }.body()
        response.account?.toDomain() ?: error("No account data in response")
    }

    private fun AccountDto.toDomain(): Account {
        val providerType = if (type == "mobile_money") AccountType.MOBILE_MONEY else AccountType.BANK
        val last4 = accountNumberLast4 ?: ""
        return Account(
            id = id,
            number = last4,
            type = providerType,
            providerId = providerId?.toString() ?: "",
            providerName = providerName ?: "",
            displayName = accountLabel?.takeIf { it.isNotBlank() } ?: "${providerName ?: ""} $last4",
            currency = providerCurrency.orEmpty(),
            currencySymbol = providerCurrencySymbol.orEmpty(),
            countryCode = providerCountryCode.orEmpty(),
            isDefault = isDefault == 1,
            isActive = isActive == 1,
            accountLabel = accountLabel?.takeIf { it.isNotBlank() },
            accountHolderName = accountHolderName,
            lastTransactionAt = lastTransactionAt
        )
    }
}
