package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.test.runTest
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.mypayment.gh.feature.account.di.testDashboardModule
import org.mypayment.gh.feature.account.domain.AccountRepository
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
        val providerId = 1
        val accountNumber = "0241234567"
        val initialCount = fakeRepository.getAccountCount()

        val result = useCase(providerId = providerId, accountNumber = accountNumber)

        assertTrue(result is ApiResult.Success)
        val account = (result as ApiResult.Success).data
        assertEquals(accountNumber, account.number)
        assertEquals(providerId.toString(), account.providerId)
        assertEquals(initialCount + 1, fakeRepository.getAccountCount())
    }

    @Test
    fun `invoke returns error when repository fails`() = runTest {
        fakeRepository.shouldReturnError = true

        val result = useCase(providerId = 4, accountNumber = "1234567890")

        assertTrue(result is ApiResult.Error)
    }

    @Test
    fun `invoke creates account with correct display name`() = runTest {
        val accountNumber = "0241234567"

        val result = useCase(providerId = 1, accountNumber = accountNumber)

        assertTrue(result is ApiResult.Success)
        val account = (result as ApiResult.Success).data
        assertEquals("MTN Mobile Money 4567", account.displayName)
    }
}
