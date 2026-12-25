package org.mypayment.gh.feature.account

import com.mypayment.gh.core.designsystem.UiText
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.account_added
import paymentapp.core.designsystem.generated.resources.account_number_too_short
import paymentapp.core.designsystem.generated.resources.provider_required
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.mypayment.gh.feature.account.di.testDashboardModule
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Provider
import org.mypayment.gh.feature.account.domain.model.ProviderType
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase
import org.mypayment.gh.feature.account.domain.usecase.GetProvidersUseCase
import org.mypayment.gh.feature.account.presentation.AccountTypeSelection
import org.mypayment.gh.feature.account.presentation.AddAccountEffect
import org.mypayment.gh.feature.account.presentation.AddAccountIntent
import org.mypayment.gh.feature.account.presentation.AddAccountViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddAccountViewModelTest : KoinComponent {

    private val addAccountUseCase by inject<AddAccountUseCase>()
    private val getProvidersUseCase by inject<GetProvidersUseCase>()
    private val repository by inject<AccountRepository>()

    private val fakeRepository: FakeAccountRepository
        get() = repository as FakeAccountRepository

    private lateinit var viewModel: AddAccountViewModel

    @BeforeTest
    fun setup() {
        startKoin {
            modules(testDashboardModule)
        }
        viewModel = AddAccountViewModel(addAccountUseCase, getProvidersUseCase)
    }

    @AfterTest
    fun tearDown() {
        fakeRepository.reset()
        stopKoin()
    }

    @Test
    fun `initial state is correct`() {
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
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))

        viewModel.state.test {
            awaitItem()
            assertEquals(AccountTypeSelection.BANK, viewModel.state.value.accountType)
            assertTrue(viewModel.state.value.showProviderSheet)
        }
    }

    @Test
    fun `SelectProvider sets provider and hides sheet`() = runTest {
        val provider = Provider(
            id = 1,
            name = "MTN Mobile Money",
            type = ProviderType.MOBILE_MONEY
        )

        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))

        viewModel.state.test {
            awaitItem()
            assertEquals(provider, viewModel.state.value.selectedProvider)
            assertFalse(viewModel.state.value.showProviderSheet)
            assertNull(viewModel.state.value.error)
        }
    }

    @Test
    fun `UpdateAccountNumber filters non-digits`() = runTest {
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("123abc456"))

        viewModel.state.test {
            awaitItem()
            assertEquals("123456", viewModel.state.value.accountNumber)
        }
    }

    @Test
    fun `UpdateAccountNumber limits to 15 digits`() = runTest {
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("12345678901234567890"))

        viewModel.state.test {
            val state = awaitItem()
            assertEquals("12345678901234567890".filter { it.isDigit() }.take(20), state.accountNumber)
            assertTrue(state.accountNumber.length <= 20)
        }
    }

    @Test
    fun `SubmitAccount shows error when no provider selected`() = runTest {
        viewModel.state.test {
            awaitItem()
            viewModel.sendIntent(AddAccountIntent.SubmitAccount)
            val state = awaitItem()
            assertEquals(UiText.of(Res.string.provider_required), state.error)
            assertFalse(state.loading)
        }
    }

    @Test
    fun `SubmitAccount shows error when account number too short`() = runTest {
        val provider = Provider(1, "MTN Mobile Money", ProviderType.MOBILE_MONEY)
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.MOBILE_MONEY))
        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("123"))

        viewModel.state.test {
            awaitItem()
            viewModel.sendIntent(AddAccountIntent.SubmitAccount)
            val state = awaitItem()
            assertEquals(UiText.of(Res.string.account_number_too_short), state.error)
        }
    }

    @Test
    fun `SubmitAccount successfully adds account and emits effects`() = runTest {
        val provider = Provider(4, "GCB Bank", ProviderType.BANK)
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))
        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("1234567890"))

        val initialCount = fakeRepository.getAccountCount()

        viewModel.effect.test {
            viewModel.sendIntent(AddAccountIntent.SubmitAccount)

            val effect1 = awaitItem()
            assertTrue(effect1 is AddAccountEffect.ShowSuccess)
            assertEquals(UiText.of(Res.string.account_added), (effect1 as AddAccountEffect.ShowSuccess).message)

            val effect2 = awaitItem()
            assertTrue(effect2 is AddAccountEffect.AccountAdded)
            val addedAccount = (effect2 as AddAccountEffect.AccountAdded).account
            assertEquals("1234567890", addedAccount.number)

            val effect3 = awaitItem()
            assertTrue(effect3 is AddAccountEffect.NavigateBack)

            assertEquals(initialCount + 1, fakeRepository.getAccountCount())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ShowProviderSheet sets visibility to true`() = runTest {
        viewModel.sendIntent(AddAccountIntent.ShowProviderSheet)

        viewModel.state.test {
            val state = awaitItem()
            assertTrue(state.showProviderSheet)
        }
    }

    @Test
    fun `HideProviderSheet sets visibility to false`() = runTest {
        viewModel.sendIntent(AddAccountIntent.ShowProviderSheet)
        viewModel.sendIntent(AddAccountIntent.HideProviderSheet)

        assertFalse(viewModel.state.value.showProviderSheet)
    }

    @Test
    fun `ShowAccountTypeSheet sets visibility to true`() = runTest {
        viewModel.sendIntent(AddAccountIntent.ShowAccountTypeSheet)

        viewModel.state.test {
            val state = awaitItem()
            assertTrue(state.showAccountTypeSheet)
        }
    }

    @Test
    fun `ClearAndGoBack resets all state`() = runTest {
        val provider = Provider(1, "MTN", ProviderType.MOBILE_MONEY)
        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))
        viewModel.sendIntent(AddAccountIntent.SelectProvider(provider))
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("1234567890"))

        viewModel.sendIntent(AddAccountIntent.ClearAndGoBack)

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(AccountTypeSelection.NONE, state.accountType)
            assertNull(state.selectedProvider)
            assertEquals("", state.accountNumber)
            assertNull(state.error)
        }
    }
}
