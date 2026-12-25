package org.mypayment.gh.feature.request

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.defaultPagination
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.account.data.MockAccountRepository
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.SetAccountActiveUseCase
import org.mypayment.gh.feature.request.domain.model.PaymentRequest
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCase
import org.mypayment.gh.feature.request.presentation.CreateRequestEffect
import org.mypayment.gh.feature.request.presentation.CreateRequestIntent
import org.mypayment.gh.feature.request.presentation.CreateRequestViewModel
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.account_required
import paymentapp.core.designsystem.generated.resources.amount_required
import paymentapp.core.designsystem.generated.resources.create_request_failed
import paymentapp.core.designsystem.generated.resources.error_generic
import paymentapp.core.designsystem.generated.resources.request_created
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class Refused : BusinessException(feature = "request")

class CreateRequestViewModelTest : ViewModelTest() {

    private fun account(id: Long, lastUsed: String? = null) = Account(
        id = id, number = "1234", type = AccountType.BANK, providerId = "1", providerName = "GCB",
        displayName = "GCB 1234", currency = "GHS", lastTransactionAt = lastUsed
    )

    private var accounts: ApiResult<PaginatedResult<Account>> =
        ApiResult.Success(PaginatedResult(listOf(account(1), account(2, "2026-01-01")), defaultPagination()))
    private var createResult: ApiResult<PaymentRequest>? = null
    private val created = mutableListOf<Pair<Int, String?>>()
    private val setActive = SetAccountActiveUseCase(MockAccountRepository())
    private var gate: CompletableDeferred<Unit>? = null

    private fun viewModel() = CreateRequestViewModel(
        getAccountsUseCase = object : GetAccountsUseCase {
            override suspend fun invoke(page: Int, perPage: Int): ApiResult<PaginatedResult<Account>> {
                gate?.await()
                return accounts
            }
        },
        createPaymentRequestUseCase = object : CreatePaymentRequestUseCase {
            override suspend fun invoke(
                payoutAccountId: Int,
                amount: String?,
                payerSetsAmount: Boolean,
                currency: String,
                description: String?,
                expiresInHours: Int
            ): ApiResult<PaymentRequest> {
                created.add(payoutAccountId to amount)
                return createResult ?: ApiResult.Success(
                    PaymentRequest(
                        id = "5", amount = amount, currency = currency, allowPayerAmount = payerSetsAmount,
                        description = description, account = account(payoutAccountId.toLong()),
                        paymentLink = "link", token = "token"
                    )
                )
            }
        },
        setAccountActiveUseCase = setActive
    )

    @Test
    fun `accounts load most recently used first`() = runTest {
        val viewModel = viewModel()

        assertEquals(listOf(2L, 1L), viewModel.state.value.accounts.map { it.id })
        assertFalse(viewModel.state.value.isLoadingAccounts)
    }

    @Test
    fun `failed account load can be retried`() = runTest {
        val success = accounts
        accounts = ApiResult.Error(AppException.Network())
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.accountsLoadFailed)

        accounts = success
        viewModel.sendIntent(CreateRequestIntent.RetryLoadAccounts)

        assertFalse(viewModel.state.value.accountsLoadFailed)
        assertEquals(2, viewModel.state.value.accounts.size)
    }

    @Test
    fun `retry is ignored while loading`() = runTest {
        gate = CompletableDeferred()
        val viewModel = viewModel()

        viewModel.sendIntent(CreateRequestIntent.RetryLoadAccounts)
        assertTrue(viewModel.state.value.isLoadingAccounts)
        gate?.complete(Unit)

        assertFalse(viewModel.state.value.isLoadingAccounts)
    }

    @Test
    fun `screen follows an account being deactivated and reactivated`() = runTest {
        val viewModel = viewModel()
        viewModel.sendIntent(CreateRequestIntent.SelectAccount(1))

        setActive(1, isActive = false)
        assertEquals(listOf(2L), viewModel.state.value.accounts.map { it.id })
        assertEquals(listOf(1L), viewModel.state.value.inactiveAccounts.map { it.id })
        assertNull(viewModel.state.value.selectedAccount)

        viewModel.sendIntent(CreateRequestIntent.SelectAccount(2))
        setActive(1, isActive = true)
        assertEquals(2, viewModel.state.value.accounts.size)
        assertEquals(2L, viewModel.state.value.selectedAccount?.id)
    }

    @Test
    fun `amount accepts one point and two decimals`() = runTest {
        val viewModel = viewModel()
        fun type(value: String) = viewModel.sendIntent(CreateRequestIntent.UpdateAmount(value))

        type("12a.34")
        assertEquals("12.34", viewModel.state.value.amount)
        type("1.2.3")
        type("1.234")
        assertEquals("12.34", viewModel.state.value.amount)
    }

    @Test
    fun `letting the payer choose clears the amount`() = runTest {
        val viewModel = viewModel()
        viewModel.sendIntent(CreateRequestIntent.UpdateAmount("10"))

        viewModel.sendIntent(CreateRequestIntent.ToggleAllowPayerAmount(false))
        assertEquals("10", viewModel.state.value.amount)
        viewModel.sendIntent(CreateRequestIntent.ToggleAllowPayerAmount(true))
        assertEquals("", viewModel.state.value.amount)
        viewModel.sendIntent(CreateRequestIntent.UpdateDescription("Lunch"))
        assertEquals("Lunch", viewModel.state.value.description)
    }

    @Test
    fun `an account and an amount are required`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(CreateRequestIntent.CreatePaymentRequest)
        assertEquals(UiText.of(Res.string.account_required), viewModel.state.value.error)

        viewModel.sendIntent(CreateRequestIntent.SelectAccount(1))
        viewModel.sendIntent(CreateRequestIntent.CreatePaymentRequest)
        assertEquals(UiText.of(Res.string.amount_required), viewModel.state.value.error)
        assertTrue(created.isEmpty())
    }

    @Test
    fun `created request opens sharing and resets the form`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()
        viewModel.sendIntent(CreateRequestIntent.SelectAccount(1))
        viewModel.sendIntent(CreateRequestIntent.UpdateAmount("10"))
        viewModel.sendIntent(CreateRequestIntent.UpdateDescription("Lunch"))

        viewModel.sendIntent(CreateRequestIntent.CreatePaymentRequest)

        assertEquals(CreateRequestEffect.ShowSuccess(UiText.of(Res.string.request_created)), effects[0])
        assertEquals(
            CreateRequestEffect.NavigateToShare("5", "10", false, "Lunch", 1, "link", "token", "GHS"),
            effects[1]
        )
        assertEquals("", viewModel.state.value.amount)
        assertNull(viewModel.state.value.selectedAccount)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `request without amount or description can be created`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()
        viewModel.sendIntent(CreateRequestIntent.SelectAccount(1))
        viewModel.sendIntent(CreateRequestIntent.ToggleAllowPayerAmount(true))

        viewModel.sendIntent(CreateRequestIntent.CreatePaymentRequest)

        assertEquals(listOf<Pair<Int, String?>>(1 to null), created)
        assertEquals(
            CreateRequestEffect.NavigateToShare("5", "", true, "", 1, "link", "token", "GHS"),
            effects[1]
        )
    }

    @Test
    fun `refused request shows the error`() = runTest {
        createResult = ApiResult.Error(Refused())
        val viewModel = viewModel()
        val effects = viewModel.effect.record()
        viewModel.sendIntent(CreateRequestIntent.SelectAccount(1))
        viewModel.sendIntent(CreateRequestIntent.UpdateAmount("10"))

        viewModel.sendIntent(CreateRequestIntent.CreatePaymentRequest)

        assertEquals(UiText.of(Res.string.create_request_failed), viewModel.state.value.error)
        assertEquals(
            listOf<CreateRequestEffect>(CreateRequestEffect.ShowError(UiText.of(Res.string.error_generic))),
            effects
        )
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `new account is listed and selected`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.sendIntent(CreateRequestIntent.NavigateToAddAccount)
        viewModel.sendIntent(CreateRequestIntent.OnAccountAdded(account(9)))

        assertEquals(listOf<CreateRequestEffect>(CreateRequestEffect.NavigateToAddAccount), effects)
        assertEquals(9L, viewModel.state.value.selectedAccount?.id)
        assertEquals(3, viewModel.state.value.accounts.size)
    }
}
