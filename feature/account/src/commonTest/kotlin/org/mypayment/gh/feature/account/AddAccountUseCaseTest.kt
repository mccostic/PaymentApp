package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.test.runTest
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.mypayment.gh.feature.account.di.testDashboardModule
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AddAccountUseCaseTest : KoinComponent {

    private val useCase by inject<AddAccountUseCase>()
    private val repository by inject<AccountRepository>()

    private val fakeRepository: FakeAccountRepository
        get() = repository as FakeAccountRepository

    @BeforeTest
    fun setup() {
        startKoin {
            modules(testDashboardModule)
        }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `invoke successfully adds account`() = runTest {
        // Given
        val accountType = AccountType.MOBILE_MONEY
        val providerId = "mtn"
        val accountNumber = "0241234567"
        val initialCount = fakeRepository.getAccountCount()

        // When
        val result = useCase(accountType, providerId, accountNumber)

        // Then
        assertTrue(result is ApiResult.Success)
        val account = (result as ApiResult.Success).data
        assertEquals(accountNumber, account.number)
        assertEquals(providerId, account.providerId)
        assertEquals(accountType, account.type)
        assertEquals(initialCount + 1, fakeRepository.getAccountCount())
    }

    @Test
    fun `invoke returns error when repository fails`() = runTest {
        // Given
        fakeRepository.shouldReturnError = true

        // When
        val result = useCase(AccountType.BANK, "gcb", "1234567890")

        // Then
        assertTrue(result is ApiResult.Error)
    }

    @Test
    fun `invoke creates account with correct display name`() = runTest {
        // Given
        val accountNumber = "0241234567"

        // When
        val result = useCase(AccountType.MOBILE_MONEY, "mtn", accountNumber)

        // Then
        assertTrue(result is ApiResult.Success)
        val account = (result as ApiResult.Success).data
        assertEquals("MTN Mobile Money 4567", account.displayName)
    }
}
