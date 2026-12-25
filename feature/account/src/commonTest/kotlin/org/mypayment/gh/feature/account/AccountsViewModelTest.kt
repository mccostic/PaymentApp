package org.mypayment.gh.feature.account

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.PaginationInfo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.SetAccountActiveUseCase
import org.mypayment.gh.feature.account.domain.usecase.UpdateAccountUseCase
import org.mypayment.gh.feature.account.presentation.AccountsEffect
import org.mypayment.gh.feature.account.presentation.AccountsIntent
import org.mypayment.gh.feature.account.presentation.AccountsViewModel
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.error_generic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class Refused : BusinessException(feature = "accounts")

class AccountsViewModelTest : ViewModelTest() {

    private fun account(id: Long, isDefault: Boolean = false, isActive: Boolean = true, label: String? = null) = Account(
        id = id,
        number = "000$id",
        type = AccountType.BANK,
        providerId = "1",
        providerName = "GCB Bank",
        displayName = label ?: "GCB Bank 000$id",
        isDefault = isDefault,
        isActive = isActive,
        accountLabel = label
    )

    private fun page(vararg accounts: Account, number: Int = 1, hasNext: Boolean = false) = ApiResult.Success(
        PaginatedResult(accounts.toList(), PaginationInfo(number, 20, accounts.size, 2, hasNext, number > 1))
    )

    private val pages = mutableMapOf<Int, ApiResult<PaginatedResult<Account>>>(
        1 to page(account(1, isDefault = true), account(2, label = "Savings"))
    )
    private val requestedPages = mutableListOf<Int>()
    private val updates = mutableListOf<Triple<Int, Boolean?, String?>>()
    private var updateResult: ApiResult<Unit> = ApiResult.Success(Unit)
    private val activeRepository = FakeAccountRepository()
    private var gate: CompletableDeferred<Unit>? = null

    private fun viewModel() = AccountsViewModel(
        getAccountsUseCase = object : GetAccountsUseCase {
            override suspend fun invoke(page: Int, perPage: Int): ApiResult<PaginatedResult<Account>> {
                requestedPages.add(page)
                if (page > 1) gate?.await()
                return pages.getValue(page)
            }
        },
        updateAccountUseCase = object : UpdateAccountUseCase {
            override suspend fun invoke(id: Int, isDefault: Boolean?, isActive: Boolean?, accountLabel: String?): ApiResult<Unit> {
                updates.add(Triple(id, isDefault, accountLabel))
                return updateResult
            }
        },
        setAccountActiveUseCase = SetAccountActiveUseCase(
            object : org.mypayment.gh.feature.account.domain.AccountRepository by activeRepository {
                override suspend fun setAccountActive(id: Int, isActive: Boolean): ApiResult<Unit> {
                    gate?.await()
                    return updateResult
                }
            }
        )
    )

    private fun AccountsViewModel.account(id: Long) = state.value.accounts.first { it.id == id }

    @Test
    fun `accounts load when the screen opens and on refresh`() = runTest {
        val viewModel = viewModel()
        assertEquals(listOf(1L, 2L), viewModel.state.value.accounts.map { it.id })
        assertFalse(viewModel.state.value.isLoading)

        pages[1] = page(account(3))
        viewModel.sendIntent(AccountsIntent.LoadAccounts(refresh = true))

        assertEquals(listOf(3L), viewModel.state.value.accounts.map { it.id })
        assertFalse(viewModel.state.value.isRefreshing)
    }

    @Test
    fun `failed load ends the spinner and reports the problem`() = runTest {
        pages[1] = ApiResult.Error(AppException.Network())
        val viewModel = viewModel()
        val effects = viewModel.commonEffect.record()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(listOf<CommonEffect>(CommonEffect.NetworkIssue), effects)
    }

    @Test
    fun `next page is appended once while it loads`() = runTest {
        pages[1] = page(account(1), hasNext = true)
        pages[2] = page(account(2), number = 2)
        val viewModel = viewModel()
        gate = CompletableDeferred()

        viewModel.sendIntent(AccountsIntent.LoadMore)
        viewModel.sendIntent(AccountsIntent.LoadMore)
        assertTrue(viewModel.state.value.isLoadingMore)
        gate?.complete(Unit)

        assertEquals(listOf(1, 2), requestedPages)
        assertEquals(listOf(1L, 2L), viewModel.state.value.accounts.map { it.id })
        assertEquals(2, viewModel.state.value.currentPage)
        assertFalse(viewModel.state.value.isLoadingMore)

        viewModel.sendIntent(AccountsIntent.LoadMore)
        assertEquals(listOf(1, 2), requestedPages)
    }

    @Test
    fun `failed next page keeps the list`() = runTest {
        pages[1] = page(account(1), hasNext = true)
        pages[2] = ApiResult.Error(AppException.Network())
        val viewModel = viewModel()

        viewModel.sendIntent(AccountsIntent.LoadMore)

        assertEquals(1, viewModel.state.value.accounts.size)
        assertFalse(viewModel.state.value.isLoadingMore)
    }

    @Test
    fun `editing sheet opens with the account values and closes`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(viewModel.account(2)))
        assertEquals("Savings", viewModel.state.value.editLabel)
        assertFalse(viewModel.state.value.hasChanges)

        viewModel.sendIntent(AccountsIntent.HideAccountSheet)
        assertNull(viewModel.state.value.editingAccount)
        assertFalse(viewModel.state.value.hasChanges)
    }

    @Test
    fun `saving without a sheet or without changes sends nothing`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AccountsIntent.SaveAccountChanges)
        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(viewModel.account(1)))
        viewModel.sendIntent(AccountsIntent.SaveAccountChanges)

        assertTrue(updates.isEmpty())
    }

    @Test
    fun `saving a new default moves the default`() = runTest {
        val viewModel = viewModel()
        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(viewModel.account(2)))
        viewModel.sendIntent(AccountsIntent.ToggleEditDefault(true))

        viewModel.sendIntent(AccountsIntent.SaveAccountChanges)

        assertEquals(listOf<Triple<Int, Boolean?, String?>>(Triple(2, true, null)), updates)
        assertFalse(viewModel.account(1).isDefault)
        assertTrue(viewModel.account(2).isDefault)
        assertEquals("Savings", viewModel.account(2).accountLabel)
        assertNull(viewModel.state.value.editingAccount)
    }

    @Test
    fun `saving a label renames only that account`() = runTest {
        val viewModel = viewModel()
        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(viewModel.account(2)))
        viewModel.sendIntent(AccountsIntent.UpdateEditLabel(" Rent "))

        viewModel.sendIntent(AccountsIntent.SaveAccountChanges)

        assertEquals("Rent", viewModel.account(2).displayName)
        assertTrue(viewModel.account(1).isDefault)

        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(viewModel.account(2)))
        viewModel.sendIntent(AccountsIntent.UpdateEditLabel(""))
        viewModel.sendIntent(AccountsIntent.SaveAccountChanges)

        assertNull(viewModel.account(2).accountLabel)
        assertEquals("GCB Bank 0002", viewModel.account(2).displayName)
    }

    @Test
    fun `refused save shows the error in the sheet`() = runTest {
        updateResult = ApiResult.Error(Refused())
        val viewModel = viewModel()
        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(viewModel.account(2)))
        viewModel.sendIntent(AccountsIntent.UpdateEditLabel("Rent"))

        viewModel.sendIntent(AccountsIntent.SaveAccountChanges)

        assertEquals(UiText.of(Res.string.error_generic), viewModel.state.value.updateError)
        assertFalse(viewModel.state.value.isUpdatingAccount)
    }

    @Test
    fun `account is deactivated after confirming and reactivated after asking`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AccountsIntent.AskToDeactivate(viewModel.account(1)))
        viewModel.sendIntent(AccountsIntent.CancelDeactivate)
        assertNull(viewModel.state.value.accountToDeactivate)

        viewModel.sendIntent(AccountsIntent.AskToDeactivate(viewModel.account(1)))
        viewModel.sendIntent(AccountsIntent.ConfirmDeactivate)
        assertFalse(viewModel.account(1).isActive)

        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(viewModel.account(1)))
        assertEquals(1L, viewModel.state.value.accountToReactivate?.id)
        viewModel.sendIntent(AccountsIntent.CancelReactivate)
        assertNull(viewModel.state.value.accountToReactivate)

        viewModel.sendIntent(AccountsIntent.ShowAccountSheet(viewModel.account(1)))
        viewModel.sendIntent(AccountsIntent.ConfirmReactivate)
        assertTrue(viewModel.account(1).isActive)
        assertNull(viewModel.state.value.busyAccountId)
    }

    @Test
    fun `confirming with nothing selected does nothing`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(AccountsIntent.ConfirmDeactivate)
        viewModel.sendIntent(AccountsIntent.ConfirmReactivate)

        assertNull(viewModel.state.value.busyAccountId)
    }

    @Test
    fun `only one account changes at a time`() = runTest {
        val viewModel = viewModel()
        gate = CompletableDeferred()

        viewModel.sendIntent(AccountsIntent.AskToDeactivate(viewModel.account(1)))
        viewModel.sendIntent(AccountsIntent.ConfirmDeactivate)
        viewModel.sendIntent(AccountsIntent.AskToDeactivate(viewModel.account(2)))
        viewModel.sendIntent(AccountsIntent.ConfirmDeactivate)
        assertEquals(1L, viewModel.state.value.busyAccountId)
        gate?.complete(Unit)

        assertFalse(viewModel.account(1).isActive)
        assertTrue(viewModel.account(2).isActive)
    }

    @Test
    fun `navigation intents become effects and added accounts are listed`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.sendIntent(AccountsIntent.NavigateToAddAccount)
        viewModel.sendIntent(AccountsIntent.RequestPaymentForAccount(2))
        viewModel.sendIntent(AccountsIntent.AccountAdded(account(9)))

        assertEquals(
            listOf(AccountsEffect.NavigateToAddAccount, AccountsEffect.RequestPaymentForAccount(2)),
            effects
        )
        assertEquals(9L, viewModel.state.value.accounts.last().id)
    }
}
