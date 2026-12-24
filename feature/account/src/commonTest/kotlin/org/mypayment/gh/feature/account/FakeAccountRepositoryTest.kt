package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.test.runTest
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
        val result = repository.getAccounts()

        assertTrue(result is ApiResult.Success)
        val accounts = result.data.data
        assertEquals(1, accounts.size)
        assertEquals("MTN 7890", accounts.first().displayName)
    }

    @Test
    fun `addAccount successfully adds new account`() = runTest {
        val initialCount = repository.getAccountCount()

        val result = repository.addAccount(
            providerId = 4,
            accountNumber = "0987654321",
            accountLabel = null,
            accountHolderName = null,
            isDefault = false
        )

        assertTrue(result is ApiResult.Success)
        val account = (result as ApiResult.Success).data
        assertEquals("0987654321", account.number)
        assertEquals("GCB Bank", account.providerName)
        assertEquals(initialCount + 1, repository.getAccountCount())
    }

    @Test
    fun `getAccounts returns error when configured`() = runTest {
        repository.shouldReturnError = true

        val result = repository.getAccounts()

        assertTrue(result is ApiResult.Error)
    }

    @Test
    fun `addAccount returns error when configured`() = runTest {
        repository.shouldReturnError = true

        val result = repository.addAccount(
            providerId = 1,
            accountNumber = "0241234567",
            accountLabel = null,
            accountHolderName = null,
            isDefault = false
        )

        assertTrue(result is ApiResult.Error)
    }

    @Test
    fun `updateAccount updates account fields`() = runTest {
        val result = repository.updateAccount(
            id = 1,
            isDefault = true,
            isActive = null,
            accountLabel = "My MTN"
        )

        assertTrue(result is ApiResult.Success)
        val account = (repository.getAccounts() as ApiResult.Success).data.data.first { it.id == 1L }
        assertEquals(true, account.isDefault)
        assertEquals("My MTN", account.accountLabel)
    }
}
