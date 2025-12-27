package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.account.domain.model.AccountType
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FakeAccountRepositoryTest {

    private lateinit var repository: FakeAccountRepository

    @BeforeTest
    fun setup() {
        repository = FakeAccountRepository()
    }

    @AfterTest
    fun tearDown() {
        repository.reset()
    }

    @Test
    fun `getAccounts returns initial accounts`() = runTest {
        // When
        val result = repository.getAccounts()

        // Then
        assertTrue(result is ApiResult.Success)
        val accounts = result.data
        assertEquals(1, accounts.size)
        assertEquals("MTN 7890", accounts.first().displayName)
    }

    @Test
    fun `addAccount successfully adds new account`() = runTest {
        // Given
        val initialCount = repository.getAccountCount()

        // When
        val result = repository.addAccount(
            AccountType.BANK,
            "gcb",
            "0987654321"
        )

        // Then
        assertTrue(result is ApiResult.Success)
        val account = (result as ApiResult.Success).data
        assertEquals("0987654321", account.number)
        assertEquals("GCB Bank", account.providerName)
        assertEquals(initialCount + 1, repository.getAccountCount())
    }

    @Test
    fun `getAccounts returns error when configured`() = runTest {
        // Given
        repository.shouldReturnError = true

        // When
        val result = repository.getAccounts()

        // Then
        assertTrue(result is ApiResult.Error)
    }

    @Test
    fun `addAccount returns error when configured`() = runTest {
        // Given
        repository.shouldReturnError = true

        // When
        val result = repository.addAccount(
            AccountType.MOBILE_MONEY,
            "mtn",
            "0241234567"
        )

        // Then
        assertTrue(result is ApiResult.Error)
    }

    @Test
    fun `deleteAccount removes account from list`() = runTest {
        // Given
        val accountsResult = repository.getAccounts() as ApiResult.Success
        val accountToDelete = accountsResult.data.first()
        val initialCount = repository.getAccountCount()

        // When
        val result = repository.deleteAccount(accountToDelete.id)

        // Then
        assertTrue(result is ApiResult.Success)
        assertEquals(initialCount - 1, repository.getAccountCount())
    }
}
