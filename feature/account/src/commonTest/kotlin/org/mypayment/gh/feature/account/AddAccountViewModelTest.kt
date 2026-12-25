package org.mypayment.gh.feature.account

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.network.BusinessException
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.account.data.MockProviderRepository
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.model.Provider
import org.mypayment.gh.feature.account.domain.model.ProviderType
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.GetProvidersUseCaseImpl
import org.mypayment.gh.feature.account.presentation.AccountTypeSelection
import org.mypayment.gh.feature.account.presentation.AddAccountEffect
import org.mypayment.gh.feature.account.presentation.AddAccountIntent
import org.mypayment.gh.feature.account.presentation.AddAccountViewModel
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.account_added
import paymentapp.core.designsystem.generated.resources.account_number_too_short
import paymentapp.core.designsystem.generated.resources.add_account_failed
import paymentapp.core.designsystem.generated.resources.provider_required
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class Rejected : BusinessException(feature = "accounts")

class AddAccountViewModelTest : ViewModelTest() {

    private val repository = FakeAccountRepository()
    private val bank = Provider(4, "GCB Bank", ProviderType.BANK, currency = "GHS", countryCode = "GH")

    private fun viewModel() = AddAccountViewModel(
        AddAccountUseCaseImpl(repository),
        GetProvidersUseCaseImpl(MockProviderRepository())
    )

    private fun AddAccountViewModel.fill(type: AccountTypeSelection = AccountTypeSelection.BANK) {
        sendIntent(AddAccountIntent.SelectAccountType(type))
        sendIntent(AddAccountIntent.SelectProvider(bank))
        sendIntent(AddAccountIntent.UpdateAccountNumber("1234567890"))
    }

    @Test
    fun `choosing a type loads its providers`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))
        assertTrue(viewModel.state.value.providers.all { it.type == ProviderType.BANK })
        assertTrue(viewModel.state.value.showProviderSheet)
        assertFalse(viewModel.state.value.providersLoading)

        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.MOBILE_MONEY))
        assertTrue(viewModel.state.value.providers.all { it.type == ProviderType.MOBILE_MONEY })
    }

    @Test
    fun `choosing a provider closes the sheet`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AddAccountIntent.SelectProvider(bank))

        assertEquals(bank, viewModel.state.value.selectedProvider)
        assertFalse(viewModel.state.value.showProviderSheet)
    }

    @Test
    fun `account number keeps at most twenty digits`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("12a3456789012345678901"))

        assertEquals("12345678901234567890", viewModel.state.value.accountNumber)
    }

    @Test
    fun `holder name is kept`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AddAccountIntent.UpdateAccountHolderName("Ama"))

        assertEquals("Ama", viewModel.state.value.accountHolderName)
    }

    @Test
    fun `closing the provider sheet without a choice resets the type`() = runTest {
        val viewModel = viewModel()
        viewModel.sendIntent(AddAccountIntent.ShowProviderSheet)
        assertTrue(viewModel.state.value.showProviderSheet)
        viewModel.sendIntent(AddAccountIntent.HideProviderSheet)
        assertFalse(viewModel.state.value.showProviderSheet)

        viewModel.sendIntent(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))
        viewModel.sendIntent(AddAccountIntent.HideProviderSheet)

        assertEquals(AccountTypeSelection.NONE, viewModel.state.value.accountType)
    }

    @Test
    fun `closing the provider sheet after a choice keeps the type`() = runTest {
        val viewModel = viewModel()
        viewModel.fill()

        viewModel.sendIntent(AddAccountIntent.HideProviderSheet)

        assertEquals(AccountTypeSelection.BANK, viewModel.state.value.accountType)
    }

    @Test
    fun `account type sheet opens and closes`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AddAccountIntent.ShowAccountTypeSheet)
        assertTrue(viewModel.state.value.showAccountTypeSheet)

        viewModel.sendIntent(AddAccountIntent.HideAccountTypeSheet)
        assertFalse(viewModel.state.value.showAccountTypeSheet)
    }

    @Test
    fun `going back clears the form`() = runTest {
        val viewModel = viewModel()
        viewModel.fill()

        viewModel.sendIntent(AddAccountIntent.ClearAndGoBack)

        assertEquals(AccountTypeSelection.NONE, viewModel.state.value.accountType)
        assertNull(viewModel.state.value.selectedProvider)
        assertEquals("", viewModel.state.value.accountNumber)
    }

    @Test
    fun `submit needs a provider and a long enough number`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AddAccountIntent.SubmitAccount)
        assertEquals(UiText.of(Res.string.provider_required), viewModel.state.value.error)

        viewModel.sendIntent(AddAccountIntent.SelectProvider(bank))
        viewModel.sendIntent(AddAccountIntent.UpdateAccountNumber("123"))
        viewModel.sendIntent(AddAccountIntent.SubmitAccount)
        assertEquals(UiText.of(Res.string.account_number_too_short), viewModel.state.value.error)
    }

    @Test
    fun `successful submit reports the account and goes back`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()
        val before = repository.getAccountCount()
        viewModel.fill()

        viewModel.sendIntent(AddAccountIntent.SubmitAccount)

        assertEquals(before + 1, repository.getAccountCount())
        assertEquals(AddAccountEffect.ShowSuccess(UiText.of(Res.string.account_added)), effects[0])
        assertEquals("GHS", assertIs<AddAccountEffect.AccountAdded>(effects[1]).account.currency)
        assertEquals(AddAccountEffect.NavigateBack, effects[2])
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `mobile money account with a holder name can be added`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()
        viewModel.fill(AccountTypeSelection.MOBILE_MONEY)
        viewModel.sendIntent(AddAccountIntent.UpdateAccountHolderName("Ama"))

        viewModel.sendIntent(AddAccountIntent.SubmitAccount)

        val added = effects.filterIsInstance<AddAccountEffect.AccountAdded>().single().account
        assertEquals("Ama", added.accountHolderName)
        assertEquals(AccountType.BANK, added.type) // the fake decides the type from the provider id
    }

    @Test
    fun `business error is shown on the form and as an effect`() = runTest {
        repository.shouldReturnError = true
        repository.errorToReturn = Rejected()
        val viewModel = viewModel()
        val effects = viewModel.effect.record()
        viewModel.fill()

        viewModel.sendIntent(AddAccountIntent.SubmitAccount)

        val message = UiText.of(Res.string.add_account_failed)
        assertEquals(message, viewModel.state.value.error)
        assertEquals(listOf<AddAccountEffect>(AddAccountEffect.ShowError(message)), effects)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `other errors become a common effect`() = runTest {
        repository.shouldReturnError = true
        val viewModel = viewModel()
        val effects = viewModel.commonEffect.record()
        viewModel.fill()

        viewModel.sendIntent(AddAccountIntent.SubmitAccount)

        assertEquals(listOf<CommonEffect>(CommonEffect.NetworkIssue), effects)
    }
}
