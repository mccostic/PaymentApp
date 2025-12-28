package org.mypayment.gh.feature.account

import androidx.compose.ui.graphics.Color
import app.cash.turbine.test
import com.mypayment.gh.core.network.ApiError
import com.mypayment.gh.core.network.AppException
import kotlinx.coroutines.test.runTest
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase
import org.mypayment.gh.feature.account.presentation.AccountTypeSelection
import org.mypayment.gh.feature.account.presentation.AddAccountEffect
import org.mypayment.gh.feature.account.presentation.AddAccountIntent
import org.mypayment.gh.feature.account.presentation.AddAccountViewModel
import org.mypayment.gh.feature.account.presentation.Provider
import org.mypayment.gh.feature.account.di.testDashboardModule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddAccountViewModelTest : KoinComponent {

    private val addAccountUseCase by inject<AddAccountUseCase>()
    private val repository by inject<AccountRepository>()

    private val fakeRepository: FakeAccountRepository
        get() = repository as FakeAccountRepository

    private lateinit var viewModel: AddAccountViewModel

    @BeforeTest
    fun setup() {
        startKoin {
            modules(testDashboardModule)
        }
        viewModel = AddAccountViewModel(addAccountUseCase)
    }

    @AfterTest
    fun tearDown() {
        fakeRepository.reset()
        stopKoin()
    }

    @Test
    fun `initial state is correct`() {
        // Then
        assertEquals(AccountTypeSelection.NONE, viewModel.state.value.accountType)
        assertNull(viewModel.state.value.selectedProvider)
        assertEquals("", viewModel.state.value.accountNumber)
        assertFalse(viewModel.state.value.showProviderSheet)
        assertFalse(viewModel.state.value.showAccountTypeSheet)
        assertFalse(viewModel.state.value.loading)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `SelectAccountType sets account type and shows provider sheet`() = runTest {
        // When
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))

        viewModel.state.test {
            awaitItem()
            // Then
            assertEquals(AccountTypeSelection.BANK, viewModel.state.value.accountType)
            assertTrue(viewModel.state.value.showProviderSheet)
            assertTrue(viewModel.state.value.providers.isNotEmpty())
        }
    }

    @Test
    fun `SelectProvider sets provider and hides sheet`() = runTest {
        // Given
        val provider = Provider(
            id = "mtn",
            name = "MTN Mobile Money",
            color = Color.Yellow
        )

        // When
        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))

        viewModel.state.test {
            awaitItem()
            // Then
            assertEquals(provider, viewModel.state.value.selectedProvider)
            assertFalse(viewModel.state.value.showProviderSheet)
            assertNull(viewModel.state.value.error)
        }


    }

    @Test
    fun `UpdateAccountNumber filters non-digits`() = runTest {
        // When
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("123abc456"))

        viewModel.state.test {
            awaitItem()
            // Then
            assertEquals("123456", viewModel.state.value.accountNumber)
        }
    }

    @Test
    fun `UpdateAccountNumber limits to 15 digits`() = runTest {
        // When
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("12345678901234567890"))

        viewModel.state.test {
            val state = awaitItem()
            // Then
            assertEquals("123456789012345", state.accountNumber)
            assertEquals(15, state.accountNumber.length)
        }

    }

    @Test
    fun `SubmitAccount shows error when no provider selected`() = runTest {

        viewModel.state.test {
            // When
            awaitItem()
            viewModel.sendIntent(AddAccountIntent.SubmitAccount)
            val state = awaitItem()
            // Then
            assertEquals("Please select a provider", state.error)
            assertFalse(state.loading)
        }
    }

    @Test
    fun `SubmitAccount shows error when account number too short`() = runTest {
        // Given
        val provider = Provider("mtn", "MTN Mobile Money", Color.Yellow)
        // When
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.MOBILE_MONEY))
        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("123"))


        viewModel.state.test {
            awaitItem()
            viewModel.sendIntent(AddAccountIntent.SubmitAccount)
            val state = awaitItem()
            assertEquals("Account number must be at least 10 digits", state.error)
        }
    }

    @Test
    fun `SubmitAccount successfully adds account and emits effects`() = runTest {
        // Given
        val provider = Provider("gcb", "GCB Bank", Color.Green)
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))
        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("1234567890"))

        val initialCount = fakeRepository.getAccountCount()

        // When/Then
        viewModel.effect.test {
            viewModel.sendIntent(AddAccountIntent.SubmitAccount)

            // Should emit ShowSuccess
            val effect1 = awaitItem()
            assertTrue(effect1 is AddAccountEffect.ShowSuccess)
            assertEquals("Account added successfully", effect1.message)

            // Should emit AccountAdded
            val effect2 = awaitItem()
            assertTrue(effect2 is AddAccountEffect.AccountAdded)
            val addedAccount = effect2.account
            assertEquals("1234567890", addedAccount.number)
            assertEquals(AccountType.BANK, addedAccount.type)

            // Should emit NavigateBack
            val effect3 = awaitItem()
            assertTrue(effect3 is AddAccountEffect.NavigateBack)

            // Verify account was added to repository
            assertEquals(initialCount + 1, fakeRepository.getAccountCount())

            cancelAndIgnoreRemainingEvents()
        }
    }

   /* @Test
    fun `SubmitAccount shows error when repository fails`() = runTest {
        // Given
        val provider = Provider("mtn", "MTN Mobile Money", Color.Yellow)
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.MOBILE_MONEY))
        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("0241234567"))

        fakeRepository.shouldReturnError = true
        fakeRepository.errorToReturn = AppException.Server(500, ApiError())

        // When/Then
        viewModel.effect.test {
            viewModel.sendIntent(AddAccountIntent.SubmitAccount)

            // Should emit ShowError
            val effect = awaitItem()
            assertTrue(effect is AddAccountEffect.ShowError)

            // State should show error and not loading
            assertFalse(viewModel.state.value.loading)
            assertNotNull(viewModel.state.value.error)

            cancelAndIgnoreRemainingEvents()
        }
    }
*/
    @Test
    fun `ShowProviderSheet sets visibility to true`() = runTest {
        // When
        viewModel.sendIntent(AddAccountIntent.ShowProviderSheet)

        viewModel.state.test {
            val state = awaitItem()
            // Then
            assertTrue(state.showProviderSheet)
        }

    }

    @Test
    fun `HideProviderSheet sets visibility to false`() = runTest {
        // Given
        viewModel.sendIntent(AddAccountIntent.ShowProviderSheet)

        // When
        viewModel.sendIntent(AddAccountIntent.HideProviderSheet)

        // Then
        assertFalse(viewModel.state.value.showProviderSheet)
    }

    @Test
    fun `ShowAccountTypeSheet sets visibility to true`() = runTest {
        // When
        viewModel.sendIntent(AddAccountIntent.ShowAccountTypeSheet)

        viewModel.state.test {
            val state = awaitItem()
            // Then
            assertTrue(state.showAccountTypeSheet)
        }



    }

    @Test
    fun `ClearAndGoBack resets all state`() = runTest {
        // Given - Set up some state
        val provider = Provider("mtn", "MTN", Color.Yellow)
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))
        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("1234567890"))

        // When
        viewModel.sendIntent(AddAccountIntent.ClearAndGoBack)

        viewModel.state.test {
            val state = awaitItem()
            // Then
            assertEquals(AccountTypeSelection.NONE, state.accountType)
            assertNull(state.selectedProvider)
            assertEquals("", state.accountNumber)
            assertNull(state.error)
        }
    }
}
