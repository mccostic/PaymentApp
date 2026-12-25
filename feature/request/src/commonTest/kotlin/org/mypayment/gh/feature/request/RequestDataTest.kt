package org.mypayment.gh.feature.request

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.model.defaultPagination
import io.ktor.client.request.HttpRequestData
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.request.data.MockPaymentRequestRepository
import org.mypayment.gh.feature.request.data.MockPublicPayRepository
import org.mypayment.gh.feature.request.data.PaymentRequestRepositoryImpl
import org.mypayment.gh.feature.request.data.PublicPayRepositoryImpl
import org.mypayment.gh.feature.request.domain.PaymentAttemptResult
import org.mypayment.gh.feature.request.domain.PublicPaymentDetails
import org.mypayment.gh.feature.request.domain.model.PaymentRequestStatus
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCaseImpl
import org.mypayment.gh.feature.request.domain.usecase.GetPaymentRequestsUseCaseImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private fun <T> ApiResult<T>.data(): T = assertIs<ApiResult.Success<T>>(this).data

class RequestDataTest {

    private val requests = mutableListOf<HttpRequestData>()

    private fun repository(body: String) =
        PaymentRequestRepositoryImpl(mockClient(requests) { reply(body) }, "https://x")

    private fun publicPay(body: String) =
        PublicPayRepositoryImpl(mockClient(requests) { reply(body) }, "https://x")

    @Test
    fun `requests are mapped from the server`() = runTest {
        val body = """{"payment_requests":[
            {"id":1,"token":"abc","amount_fixed":"10.00","currency":"GHS","is_amount_flexible":1,"status":"PAID",
             "payment_link":"link","created_at":"2026-01-01 00:00:00",
             "payout_account":{"id":3,"account_number":"0241234567","account_label":"Mine","is_default":true,
                "provider":{"id":2,"name":"MTN","type":"mobile_money"}}},
            {"id":2,"status":"expired","payout_account_id":4,"created_at":"not a date"},
            {"id":3,"status":"cancelled","payout_account":{"id":5,"account_number":"123456"}},
            {"id":4,"payout_account":{"id":6,"account_number":"999999",
                "provider":{"id":7,"name":"GCB","type":"bank"}}}],
            "pagination":{"page":1,"has_next":true}}"""

        val result = GetPaymentRequestsUseCaseImpl(repository(body))(page = 1, perPage = 4).data()
        val (paid, expired, cancelled, pending) = result.data

        assertEquals(PaymentRequestStatus.PAID, paid.status)
        assertEquals("Mine", paid.account.displayName)
        assertEquals(AccountType.MOBILE_MONEY, paid.account.type)
        assertEquals(1_767_225_600_000, paid.createdAt)
        assertTrue(paid.allowPayerAmount)

        assertEquals(PaymentRequestStatus.EXPIRED, expired.status)
        assertEquals("4", expired.account.providerId)
        assertEquals("https://bankapi.pbadministration.nl/pay/2", expired.paymentLink)
        assertEquals(0L, expired.createdAt)

        assertEquals(PaymentRequestStatus.CANCELLED, cancelled.status)
        assertEquals(" 3456", cancelled.account.displayName)

        assertEquals(PaymentRequestStatus.PENDING, pending.status)
        assertEquals("GCB 9999", pending.account.displayName)
        assertTrue(result.pagination.hasNext)
        assertEquals("page=1&per_page=4", requests.single().url.encodedQuery)
    }

    @Test
    fun `empty list and a request without an account are handled`() = runTest {
        val empty = repository("{}").getPaymentRequests(page = 2).data()
        assertEquals(defaultPagination(2), empty.pagination)

        val single = repository("""{"data":{"id":8}}""").getPaymentRequest("8").data()
        assertEquals("8", single.token)
        assertEquals("", single.account.providerId)
        assertEquals(0L, single.account.id)

        assertIs<ApiResult.Error>(repository("{}").getPaymentRequest("9"))
    }

    @Test
    fun `created request is built from the form and the reply`() = runTest {
        val useCase = CreatePaymentRequestUseCaseImpl(repository("""{"id":5,"payment_link":"link"}"""))

        val result = useCase(3, "10.50", false, "GHS", "Lunch", 72).data()

        assertEquals("5", result.id)
        assertEquals("10.50", result.amount)
        assertEquals("link", result.paymentLink)
        assertEquals(3L, result.account.id)
        assertTrue("\"amount\":10.5" in requests.single().text)
    }

    @Test
    fun `incomplete create replies are errors`() = runTest {
        assertIs<ApiResult.Error>(repository("{}").createPaymentRequest(1, null, true, "EUR", null, 1))
        assertIs<ApiResult.Error>(repository("""{"id":1}""").createPaymentRequest(1, "x", true, "EUR", null, 1))
    }

    @Test
    fun `public payment details and attempt are mapped`() = runTest {
        val details = publicPay(
            """{"data":{"token":"t","amount":"5","payout_account":{"id":1,"account_number":"1",
                "provider":{"id":2,"name":"MTN"}}}}"""
        ).getPaymentDetails("t").data()
        assertEquals(PublicPaymentDetails("t", "5", "EUR", false, null, "MTN", "pending"), details)

        val attempt = publicPay("""{"data":{"id":4,"message":"ok"}}""").initiatePayment("t", "+1", 5f).data()
        assertEquals(PaymentAttemptResult(4, "pending", "ok"), attempt)
        assertEquals("https://x/api/pay/t/initiate", requests.last().url.toString())

        assertIs<AppException.Unknown>(assertIs<ApiResult.Error>(publicPay("{}").getPaymentDetails("t")).error)
        assertIs<ApiResult.Error>(publicPay("{}").initiatePayment("t", null, null))
    }

    @Test
    fun `mock payment requests can be created paged and fetched`() = runTest {
        val repository = MockPaymentRequestRepository()

        val created = repository.createPaymentRequest(1, "5", false, "EUR", null, 72).data()
        repository.createPaymentRequest(1, "6", false, "EUR", null, 72).data()

        assertEquals(created, repository.getPaymentRequest(created.id).data())
        assertIs<ApiResult.Error>(repository.getPaymentRequest("missing"))
        assertTrue(repository.getPaymentRequests(page = 1, perPage = 1).data().pagination.hasNext)
        assertTrue(repository.getPaymentRequests(page = 2, perPage = 1).data().pagination.hasPrev)
    }

    @Test
    fun `mock public pay returns details for a token`() = runTest {
        val repository = MockPublicPayRepository()

        assertEquals("abc", repository.getPaymentDetails("abc").data().token)
        assertIs<ApiResult.Error>(repository.getPaymentDetails(""))
        assertEquals("pending", repository.initiatePayment("abc", null, null).data().status)
    }
}
