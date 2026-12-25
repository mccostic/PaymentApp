package org.mypayment.gh.feature.history

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.InMemoryUserStore
import com.mypayment.gh.core.network.model.PaginatedResult
import com.mypayment.gh.core.network.model.PaginationInfo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.history.domain.model.TransactionStatus
import org.mypayment.gh.feature.history.presentation.HistoryIntent
import org.mypayment.gh.feature.history.presentation.HistoryViewModel
import org.mypayment.gh.feature.request.domain.model.PaymentRequest
import org.mypayment.gh.feature.request.domain.model.PaymentRequestStatus
import org.mypayment.gh.feature.request.domain.usecase.GetPaymentRequestsUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class Refused : BusinessException(feature = "history")

class HistoryViewModelTest : ViewModelTest() {

    private val account = Account(1, "1234", AccountType.BANK, "1", "GCB", "GCB 1234")
    private val users = InMemoryUserStore()

    private fun request(id: String, status: PaymentRequestStatus = PaymentRequestStatus.PENDING) = PaymentRequest(
        id = id, amount = null, allowPayerAmount = true, description = null, account = account,
        paymentLink = "", token = id, status = status
    )

    private fun page(vararg requests: PaymentRequest, number: Int = 1, hasNext: Boolean = false) = ApiResult.Success(
        PaginatedResult(requests.toList(), PaginationInfo(number, 20, requests.size, 2, hasNext, number > 1))
    )

    private val pages = mutableMapOf<Int, ApiResult<PaginatedResult<PaymentRequest>>>(1 to page(request("1")))
    private val requestedPages = mutableListOf<Int>()
    private var gate: CompletableDeferred<Unit>? = null

    private fun viewModel() = HistoryViewModel(
        getPaymentRequestsUseCase = object : GetPaymentRequestsUseCase {
            override suspend fun invoke(page: Int, perPage: Int): ApiResult<PaginatedResult<PaymentRequest>> {
                requestedPages.add(page)
                if (page > 1) gate?.await()
                return pages.getValue(page)
            }
        },
        userStore = users
    ).apply { sendIntent(HistoryIntent.Load()) }

    @Test
    fun `requests are shown with their statuses`() = runTest {
        pages[1] = page(
            request("1", PaymentRequestStatus.PAID),
            request("2", PaymentRequestStatus.CANCELLED),
            request("3", PaymentRequestStatus.EXPIRED),
            request("x", PaymentRequestStatus.PENDING)
        )

        val transactions = viewModel().state.value.transactions

        assertEquals(
            listOf(TransactionStatus.PAID, TransactionStatus.CANCELLED, TransactionStatus.EXPIRED, TransactionStatus.PENDING),
            transactions.map { it.status }
        )
        assertEquals(listOf(1L, 2L, 3L, 0L), transactions.map { it.id })
        assertEquals("GCB 1234", transactions.first().accountName)
        assertEquals("", transactions.first().amount)
    }

    @Test
    fun `country follows the signed in phone number`() = runTest {
        listOf("+31612345678" to "NL", "+14165550123" to "CA", "+233241234567" to "GH").forEach { (phone, country) ->
            users.save(phone, null, null)

            assertEquals(country, viewModel().state.value.countryCode)
        }
    }

    @Test
    fun `refresh reloads and failures end the spinners`() = runTest {
        val viewModel = viewModel()
        pages[1] = ApiResult.Error(Refused())

        viewModel.sendIntent(HistoryIntent.Load(refresh = true))

        assertFalse(viewModel.state.value.isRefreshing)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(1, viewModel.state.value.transactions.size)

        pages[1] = ApiResult.Error(AppException.Network())
        viewModel.sendIntent(HistoryIntent.Load(refresh = true))
        assertFalse(viewModel.state.value.isRefreshing)
    }

    @Test
    fun `next page is appended once without duplicates`() = runTest {
        pages[1] = page(request("1"), hasNext = true)
        pages[2] = page(request("1"), request("2"), number = 2)
        val viewModel = viewModel()
        gate = CompletableDeferred()

        viewModel.sendIntent(HistoryIntent.LoadMore)
        viewModel.sendIntent(HistoryIntent.LoadMore)
        assertTrue(viewModel.state.value.isLoadingMore)
        gate?.complete(Unit)

        assertEquals(listOf(1, 2), requestedPages)
        assertEquals(listOf(1L, 2L), viewModel.state.value.transactions.map { it.id })
        assertEquals(2, viewModel.state.value.currentPage)

        viewModel.sendIntent(HistoryIntent.LoadMore)
        assertEquals(listOf(1, 2), requestedPages)
    }
}
