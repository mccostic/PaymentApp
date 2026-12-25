package org.mypayment.gh.feature.request

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.BusinessException
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.request.domain.PaymentAttemptResult
import org.mypayment.gh.feature.request.domain.PublicPayRepository
import org.mypayment.gh.feature.request.domain.PublicPaymentDetails
import org.mypayment.gh.feature.request.presentation.PublicPayEffect
import org.mypayment.gh.feature.request.presentation.PublicPayIntent
import org.mypayment.gh.feature.request.presentation.PublicPayViewModel
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.amount_required
import paymentapp.core.designsystem.generated.resources.error_something_wrong
import paymentapp.core.designsystem.generated.resources.payment_initiated
import paymentapp.core.designsystem.generated.resources.payment_initiated_successfully
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class Declined : BusinessException(feature = "pay")

class PublicPayViewModelTest : ViewModelTest() {

    private var details = PublicPaymentDetails("t", "25.00", "EUR", false, null, null, "pending")
    private var detailsError: AppException? = null
    private var payResult: ApiResult<PaymentAttemptResult> = ApiResult.Success(PaymentAttemptResult(1, "pending", null))
    private val payments = mutableListOf<Triple<String, String?, Float?>>()

    private fun viewModel() = PublicPayViewModel(object : PublicPayRepository {
        override suspend fun getPaymentDetails(token: String) =
            detailsError?.let { ApiResult.Error(it) } ?: ApiResult.Success(details)

        override suspend fun initiatePayment(token: String, payerPhone: String?, amount: Float?): ApiResult<PaymentAttemptResult> {
            payments.add(Triple(token, payerPhone, amount))
            return payResult
        }
    })

    private fun loaded() = viewModel().apply { sendIntent(PublicPayIntent.LoadPayment("t")) }

    @Test
    fun `payment details load`() = runTest {
        val viewModel = loaded()

        assertEquals(details, viewModel.state.value.details)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `failed load ends the spinner`() = runTest {
        detailsError = AppException.NotFound()
        val viewModel = loaded()

        assertNull(viewModel.state.value.details)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `paying before the details load does nothing`() = runTest {
        viewModel().sendIntent(PublicPayIntent.InitiatePayment)

        assertTrue(payments.isEmpty())
    }

    @Test
    fun `payer must enter an amount when asked to`() = runTest {
        details = details.copy(payerSetsAmount = true)
        val viewModel = loaded()

        viewModel.sendIntent(PublicPayIntent.InitiatePayment)

        assertEquals(UiText.of(Res.string.amount_required), viewModel.state.value.error)
        assertTrue(payments.isEmpty())
    }

    @Test
    fun `payment sends the phone and amount`() = runTest {
        details = details.copy(payerSetsAmount = true)
        val viewModel = loaded()
        val effects = viewModel.effect.record()
        viewModel.sendIntent(PublicPayIntent.UpdatePayerPhone("+1"))
        viewModel.sendIntent(PublicPayIntent.UpdateAmount("5.5"))

        viewModel.sendIntent(PublicPayIntent.InitiatePayment)

        assertEquals(listOf<Triple<String, String?, Float?>>(Triple("t", "+1", 5.5f)), payments)
        assertTrue(viewModel.state.value.success)
        assertEquals(UiText.of(Res.string.payment_initiated), viewModel.state.value.successMessage)
        assertEquals(
            listOf<PublicPayEffect>(PublicPayEffect.ShowSuccess(UiText.of(Res.string.payment_initiated_successfully))),
            effects
        )
        assertFalse(viewModel.state.value.initiating)
    }

    @Test
    fun `refused payment shows the error`() = runTest {
        payResult = ApiResult.Error(Declined())
        val viewModel = loaded()

        viewModel.sendIntent(PublicPayIntent.InitiatePayment)

        assertEquals(UiText.of(Res.string.error_something_wrong), viewModel.state.value.error)
        assertFalse(viewModel.state.value.success)
    }
}
