package org.mypayment.gh.feature.request

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.defaultPagination
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.SetAccountActiveUseCase
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCase
import org.mypayment.gh.feature.request.presentation.CreateRequestIntent
import org.mypayment.gh.feature.request.presentation.CreateRequestViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CreateRequestViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `failed account load can be retried`() = runTest {
        var result: ApiResult<PaginatedResult<Account>> = ApiResult.Error(AppException.Network())
        val viewModel = viewModel(SetAccountActiveUseCase(FakeRepository)) { result }

        assertTrue(viewModel.state.value.accountsLoadFailed)
        assertFalse(viewModel.state.value.isLoadingAccounts)

        result = ApiResult.Success(PaginatedResult(emptyList(), defaultPagination()))
        viewModel.sendIntent(CreateRequestIntent.RetryLoadAccounts)

        assertFalse(viewModel.state.value.accountsLoadFailed)
        assertFalse(viewModel.state.value.isLoadingAccounts)
    }

    @Test
    fun `request screen follows an account being deactivated and reactivated`() = runTest {
        val setActive = SetAccountActiveUseCase(FakeRepository)
        val account = Account(
            id = 1,
            number = "1234",
            type = AccountType.BANK,
            providerId = "1",
            providerName = "GCB Bank",
            displayName = "GCB Bank 1234"
        )
        val viewModel = viewModel(setActive) {
            ApiResult.Success(PaginatedResult(listOf(account), defaultPagination()))
        }
        viewModel.sendIntent(CreateRequestIntent.SelectAccount(account.id))

        setActive(account.id, isActive = false)

        assertTrue(viewModel.state.value.accounts.isEmpty())
        assertEquals(listOf(account.id), viewModel.state.value.inactiveAccounts.map { it.id })
        assertNull(viewModel.state.value.selectedAccount)

        setActive(account.id, isActive = true)

        assertEquals(listOf(account), viewModel.state.value.accounts)
        assertTrue(viewModel.state.value.inactiveAccounts.isEmpty())
    }

    private fun viewModel(
        setActive: SetAccountActiveUseCase,
        accounts: () -> ApiResult<PaginatedResult<Account>>
    ) = CreateRequestViewModel(
        getAccountsUseCase = object : GetAccountsUseCase {
            override suspend fun invoke(page: Int, perPage: Int) = accounts()
        },
        createPaymentRequestUseCase = object : CreatePaymentRequestUseCase {
            override suspend fun invoke(
                payoutAccountId: Int,
                amount: String?,
                payerSetsAmount: Boolean,
                currency: String,
                description: String?,
                expiresInHours: Int
            ) = error("not used")
        },
        setAccountActiveUseCase = setActive
    )

    private object FakeRepository : AccountRepository {
        override suspend fun setAccountActive(id: Int, isActive: Boolean) = ApiResult.Success(Unit)
        override suspend fun getAccounts(page: Int, perPage: Int) = error("not used")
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
        ) = error("not used")
        override suspend fun updateAccount(id: Int, isDefault: Boolean?, isActive: Boolean?, accountLabel: String?) =
            error("not used")
    }
}
