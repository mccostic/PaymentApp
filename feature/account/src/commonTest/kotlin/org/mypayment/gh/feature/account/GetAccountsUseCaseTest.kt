package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.test.runTest
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.mypayment.gh.feature.account.di.testDashboardModule
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue

class GetAccountsUseCaseTest : KoinComponent {

    private val useCase by inject<GetAccountsUseCase>()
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
    fun `invoke returns list of accounts`() = runTest {
        // When
        val result = useCase()

        // Then
        assertTrue(result is ApiResult.Success)
        val accounts = (result as ApiResult.Success).data.data
        assertTrue(accounts.isNotEmpty())
    }

    @Test
    fun `invoke returns error when repository fails`() = runTest {
        // Given
        fakeRepository.shouldReturnError = true

        // When
        val result = useCase()

        // Then
        assertTrue(result is ApiResult.Error)
    }
}
