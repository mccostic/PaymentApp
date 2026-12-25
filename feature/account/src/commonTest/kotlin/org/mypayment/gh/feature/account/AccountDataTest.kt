package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.defaultPagination
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.account.data.AccountRepositoryImpl
import org.mypayment.gh.feature.account.data.MockAccountRepository
import org.mypayment.gh.feature.account.data.MockProviderRepository
import org.mypayment.gh.feature.account.data.ProviderRepositoryImpl
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.model.Provider
import org.mypayment.gh.feature.account.domain.model.ProviderType
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.GetProvidersUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.SetAccountActiveUseCase
import org.mypayment.gh.feature.account.domain.usecase.UpdateAccountUseCaseImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun <T> ApiResult<T>.data(): T = assertIs<ApiResult.Success<T>>(this).data

class AccountDataTest {

    private val requests = mutableListOf<HttpRequestData>()

    private fun accounts(body: String) = AccountRepositoryImpl(mockClient(requests) { reply(body) }, "https://x")

    @Test
    fun `accounts are mapped from the server`() = runTest {
        val body = """{"accounts":[
            {"id":1,"provider_id":2,"provider_name":"MTN","type":"mobile_money","account_number_last4":"1234",
             "account_label":"Mine","account_holder_name":"Ama","provider_currency":"GHS",
             "provider_country_code":"GH","provider_currency_symbol":"GH₵","is_default":1,"is_active":0,
             "last_transaction_at":"2026-01-01"},
            {"id":2,"account_label":" "}],
            "pagination":{"page":1,"has_next":true}}"""

        val result: PaginatedResult<Account> = accounts(body).getAccounts(page = 1, perPage = 5).data()

        assertEquals(
            Account(
                id = 1, number = "1234", type = AccountType.MOBILE_MONEY, providerId = "2", providerName = "MTN",
                displayName = "Mine", isDefault = true, isActive = false, currency = "GHS", currencySymbol = "GH₵",
                countryCode = "GH", accountLabel = "Mine", accountHolderName = "Ama", lastTransactionAt = "2026-01-01"
            ),
            result.data[0]
        )
        assertEquals(AccountType.BANK, result.data[1].type)
        assertNull(result.data[1].accountLabel)
        assertEquals("", result.data[1].providerId)
        assertTrue(result.pagination.hasNext)
        assertEquals("page=1&per_page=5", requests.single().url.encodedQuery)
    }

    @Test
    fun `empty response gives no accounts and default paging`() = runTest {
        val result = accounts("{}").getAccounts(page = 3).data()

        assertTrue(result.data.isEmpty())
        assertEquals(defaultPagination(3), result.pagination)
    }

    @Test
    fun `added account is built from the form and the new id`() = runTest {
        val result = accounts("""{"id":9}""").addAccount(
            providerId = 2, accountNumber = "0241234567", accountLabel = "Mine", accountHolderName = "Ama",
            isDefault = true, providerName = "MTN", providerType = AccountType.MOBILE_MONEY,
            providerCurrency = "GHS", providerCountryCode = "GH"
        ).data()

        assertEquals(9L, result.id)
        assertEquals("4567", result.number)
        assertEquals("MTN 4567", result.displayName)
        assertEquals(HttpMethod.Post, requests.single().method)
        assertTrue("\"account_number\":\"0241234567\"" in requests.single().text)
    }

    @Test
    fun `adding without an id is an error`() = runTest {
        val result = accounts("{}").addAccount(1, "1234567890", null, null, false)

        assertIs<AppException.Unknown>(assertIs<ApiResult.Error>(result).error)
    }

    @Test
    fun `changes are patched to the account`() = runTest {
        val repository = accounts("""{"ok":true}""")

        repository.setAccountActive(7, false).data()
        UpdateAccountUseCaseImpl(repository)(id = 7, accountLabel = "Rent").data()

        assertEquals(listOf(HttpMethod.Patch, HttpMethod.Patch), requests.map { it.method })
        assertEquals("https://x/api/accounts/7", requests.first().url.toString())
        assertEquals("""{"is_active":false}""", requests[0].text)
        assertEquals("""{"account_label":"Rent"}""", requests[1].text)
    }

    @Test
    fun `providers are mapped filtered and cached`() = runTest {
        val http = mockClient(requests) {
            reply("""{"providers":[{"id":1,"name":"MTN","type":"mobile_money","currency":"GHS","country_code":"GH"},
                {"id":2,"name":"GCB","type":"bank"}]}""")
        }
        val useCase = GetProvidersUseCaseImpl(ProviderRepositoryImpl(http, "https://x"))

        val all = useCase.invoke().data()
        useCase.invoke().data()
        useCase.invoke(ProviderType.BANK).data()
        useCase.invoke(ProviderType.MOBILE_MONEY).data()

        assertEquals(
            listOf(Provider(1, "MTN", ProviderType.MOBILE_MONEY, "GHS", "GH"), Provider(2, "GCB", ProviderType.BANK)),
            all
        )
        assertEquals(listOf(null, "bank", "mobile_money"), requests.map { it.url.parameters["type"] })
    }

    @Test
    fun `failed provider load is not cached`() = runTest {
        var status = HttpStatusCode.InternalServerError
        val repository = ProviderRepositoryImpl(mockClient(requests) { reply("{}", status) }, "https://x")

        assertIs<ApiResult.Error>(repository.getProviders())
        status = HttpStatusCode.OK

        assertTrue(repository.getProviders().data().isEmpty())
        assertEquals(2, requests.size)
    }

    @Test
    fun `mock providers can be filtered`() = runTest {
        val repository = MockProviderRepository()

        assertEquals(8, repository.getProviders().data().size)
        assertEquals(3, repository.getProviders(ProviderType.MOBILE_MONEY).data().size)
    }

    @Test
    fun `mock account repository pages adds and updates`() = runTest {
        val repository = MockAccountRepository()

        val first = repository.getAccounts(page = 1, perPage = 1).data()
        assertTrue(first.pagination.hasNext)
        assertTrue(repository.getAccounts(page = 2, perPage = 1).data().pagination.hasPrev)

        val named = repository.addAccount(3, "1234567890", "Mine", null, false).data()
        assertEquals("Mine", named.displayName)
        assertEquals("Provider 3", named.providerName)
        assertEquals("Account 7890", repository.addAccount(3, "1234567890", null, null, false).data().displayName)
        assertEquals("MTN 7890", repository.addAccount(3, "1234567890", null, null, false, "MTN").data().displayName)

        repository.setAccountActive(1, false).data()
        repository.setAccountActive(999, false).data()
        repository.updateAccount(1, isDefault = true, isActive = true, accountLabel = "Main").data()
        repository.updateAccount(1, null, null, null).data()
        val updated = repository.getAccounts().data().data.first()
        assertTrue(updated.isDefault && updated.isActive)
        assertEquals("Main", updated.accountLabel)

        assertIs<ApiResult.Error>(repository.updateAccount(999, null, null, null))
    }

    @Test
    fun `set active use case records successful changes only`() = runTest {
        val repository = FakeAccountRepository()
        val useCase = SetAccountActiveUseCase(repository)

        useCase(1, false)

        assertEquals(mapOf(1L to false), useCase.activeChanges.value)

        val failing = SetAccountActiveUseCase(
            AccountRepositoryImpl(mockClient { reply("{}", HttpStatusCode.BadRequest) }, "https://x")
        )
        failing(1, false)

        assertTrue(failing.activeChanges.value.isEmpty())
    }

    @Test
    fun `optional values can be left out`() = runTest {
        val repository: AccountRepository = accounts("""{"id":9}""")

        assertEquals(AccountType.BANK, repository.addAccount(1, "1234567890", null, null, false).data().type)
        assertEquals("1234567890".takeLast(4), AddAccountUseCaseImpl(repository)(1, "1234567890").data().number)
        UpdateAccountUseCaseImpl(repository)(9).data()
        assertEquals("{}", requests.last().text)
    }
}
