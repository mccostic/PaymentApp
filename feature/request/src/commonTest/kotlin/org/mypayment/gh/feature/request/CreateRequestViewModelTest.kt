package org.mypayment.gh.feature.request

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.defaultPagination
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCase
import org.mypayment.gh.feature.request.presentation.CreateRequestIntent
import org.mypayment.gh.feature.request.presentation.CreateRequestViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CreateRequestViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `failed account load can be retried`() {
        var result: ApiResult<PaginatedResult<Account>> = ApiResult.Error(AppException.Network())
        val getAccounts = object : GetAccountsUseCase {
            override suspend fun invoke(page: Int, perPage: Int) = result
        }
        val createRequest = object : CreatePaymentRequestUseCase {
            override suspend fun invoke(
                payoutAccountId: Int,
                amount: String?,
                payerSetsAmount: Boolean,
                currency: String,
                description: String?,
                expiresInHours: Int
            ) = error("not used")
        }

        val viewModel = CreateRequestViewModel(getAccounts, createRequest)

        assertTrue(viewModel.state.value.accountsLoadFailed)
        assertFalse(viewModel.state.value.isLoadingAccounts)

        result = ApiResult.Success(PaginatedResult(emptyList(), defaultPagination()))
        viewModel.sendIntent(CreateRequestIntent.RetryLoadAccounts)

        assertFalse(viewModel.state.value.accountsLoadFailed)
        assertFalse(viewModel.state.value.isLoadingAccounts)
    }
}
