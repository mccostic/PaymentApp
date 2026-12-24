package org.mypayment.gh.feature.account

import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.SetAccountActiveUseCase
import org.mypayment.gh.feature.account.domain.usecase.UpdateAccountUseCaseImpl
import org.mypayment.gh.feature.account.presentation.AccountsIntent
import org.mypayment.gh.feature.account.presentation.AccountsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class AccountsViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `saving a new default updates the list and closes the sheet`() = runTest {
        val repository = FakeAccountRepository()
        repository.addAccount(
            providerId = 2,
            accountNumber = "0000001234",
            accountLabel = null,
            accountHolderName = null,
            isDefault = true,
            providerName = "GCB Bank",
            providerType = AccountType.BANK,
            providerCurrency = "GHS",
            providerCountryCode = "GH"
        ) as ApiResult.Success
        val viewModel = AccountsViewModel(
            GetAccountsUseCaseImpl(repository),
            UpdateAccountUseCaseImpl(repository),
            SetAccountActiveUseCase(repository)
        )
        val first = viewModel.state.await { it.accounts.size == 2 }.accounts.first()

        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(first))
        viewModel.sendIntent(AccountsIntent.ToggleEditDefault(true))
        viewModel.sendIntent(AccountsIntent.SaveAccountChanges)

        val state = viewModel.state.await { it.editingAccount == null }
        assertEquals(listOf(true, false), state.accounts.map { it.isDefault })
        assertNull(state.updateError)
    }

    // The repository calls run on Dispatchers.IO, so wait for the state rather than assume it.
    private suspend fun <T> StateFlow<T>.await(predicate: (T) -> Boolean): T = first(predicate)
}
