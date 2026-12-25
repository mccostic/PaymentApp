package org.mypayment.gh.feature.auth

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.auth.domain.DetectCountryUseCase
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.auth.domain.SendVerificationException
import org.mypayment.gh.feature.auth.presentation.PhoneCountry
import org.mypayment.gh.feature.auth.presentation.PhoneNumberEffect
import org.mypayment.gh.feature.auth.presentation.PhoneNumberIntent
import org.mypayment.gh.feature.auth.presentation.PhoneNumberViewModel
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.phone_invalid_for_country
import paymentapp.core.designsystem.generated.resources.phone_invalid_format
import paymentapp.core.designsystem.generated.resources.phone_not_registered
import paymentapp.core.designsystem.generated.resources.phone_required
import paymentapp.core.designsystem.generated.resources.send_code_failed
import paymentapp.core.designsystem.generated.resources.sms_unavailable
import paymentapp.core.designsystem.generated.resources.too_many_attempts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PhoneNumberViewModelTest : ViewModelTest() {

    private val sentTo = mutableListOf<String>()
    private var result: ApiResult<SendVerificationCodeDomainModel> =
        ApiResult.Success(SendVerificationCodeDomainModel(phoneNumber = "+233241234567"))

    private fun viewModel(detectCountry: DetectCountryUseCase = DetectCountryUseCase { null }) = PhoneNumberViewModel(
        sendVerificationCode = SendVerificationCodeUseCase { phone ->
            sentTo.add(phone)
            result
        },
        detectCountry = detectCountry
    )

    private fun PhoneNumberViewModel.submit(phone: String) {
        sendIntent(PhoneNumberIntent.PhoneNumberChanged(phone))
        sendIntent(PhoneNumberIntent.Submit)
    }

    @Test
    fun `detected country is selected`() = runTest {
        assertEquals(PhoneCountry.NETHERLANDS, viewModel { "NL" }.state.value.country)
    }

    @Test
    fun `unknown detected country keeps the default`() = runTest {
        assertEquals(PhoneCountry.GHANA, viewModel { "FR" }.state.value.country)
    }

    @Test
    fun `late detection does not override a picked country`() = runTest {
        val detected = CompletableDeferred<String?>()
        val viewModel = viewModel { detected.await() }

        viewModel.sendIntent(PhoneNumberIntent.CountrySelected(PhoneCountry.CANADA))
        detected.complete("NL")

        assertEquals(PhoneCountry.CANADA, viewModel.state.value.country)
    }

    @Test
    fun `late detection does not change the country while typing`() = runTest {
        val detected = CompletableDeferred<String?>()
        val viewModel = viewModel { detected.await() }

        viewModel.sendIntent(PhoneNumberIntent.PhoneNumberChanged("02"))
        detected.complete("NL")

        assertEquals(PhoneCountry.GHANA, viewModel.state.value.country)
    }

    @Test
    fun `country picker opens and closes`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(PhoneNumberIntent.ShowCountryPicker)
        assertTrue(viewModel.state.value.showCountryPicker)

        viewModel.sendIntent(PhoneNumberIntent.HideCountryPicker)
        assertFalse(viewModel.state.value.showCountryPicker)
    }

    @Test
    fun `dialog is shown then hidden`() = runTest {
        val viewModel = viewModel()
        val message = UiText.Dynamic("message")
        val title = UiText.Dynamic("title")

        viewModel.sendIntent(PhoneNumberIntent.ShowDialog(message, title))
        assertTrue(viewModel.state.value.showErrorDialog)
        assertEquals(message, viewModel.state.value.error)
        assertEquals(title, viewModel.state.value.title)

        viewModel.sendIntent(PhoneNumberIntent.HideDialog)
        assertFalse(viewModel.state.value.showErrorDialog)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `blank number is rejected and the error can be cleared`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(PhoneNumberIntent.Submit)
        assertEquals(UiText.of(Res.string.phone_required), viewModel.state.value.error)

        viewModel.sendIntent(PhoneNumberIntent.ClearError)
        assertNull(viewModel.state.value.error)
        assertTrue(sentTo.isEmpty())
    }

    @Test
    fun `number that does not fit the country is rejected`() = runTest {
        val viewModel = viewModel()

        viewModel.submit("12")

        assertEquals(
            UiText.of(Res.string.phone_invalid_for_country, UiText.of(PhoneCountry.GHANA.nameResource)),
            viewModel.state.value.error
        )
        assertTrue(sentTo.isEmpty())
    }

    @Test
    fun `valid number is sent in international form and opens verification`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.submit("0241234567")

        assertEquals(listOf("+233241234567"), sentTo)
        assertEquals(listOf<PhoneNumberEffect>(PhoneNumberEffect.NavigateToVerification("+233241234567")), effects)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `each business error shows its own text`() = runTest {
        val cases = listOf(
            SendVerificationException.InvalidPhoneNumber() to Res.string.phone_invalid_format,
            SendVerificationException.PhoneNumberNotRegistered() to Res.string.phone_not_registered,
            SendVerificationException.RateLimitExceeded() to Res.string.too_many_attempts,
            SendVerificationException.ServiceUnavailable() to Res.string.sms_unavailable,
            SendVerificationException.AccountSuspended() to Res.string.send_code_failed
        )
        val viewModel = viewModel()

        cases.forEach { (error, text) ->
            result = ApiResult.Error(error)
            viewModel.submit("0241234567")

            assertEquals(UiText.of(text), viewModel.state.value.error)
            assertFalse(viewModel.state.value.loading)
        }
    }

    @Test
    fun `other errors become a common effect`() = runTest {
        result = ApiResult.Error(AppException.Network())
        val viewModel = viewModel()
        val effects = viewModel.commonEffect.record()

        viewModel.submit("0241234567")

        assertEquals(listOf<CommonEffect>(CommonEffect.NetworkIssue), effects)
        assertFalse(viewModel.state.value.loading)
    }
}
