package org.mypayment.gh.feature.verification

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.InMemoryUserStore
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.verification.domain.UserInfoDomainModel
import org.mypayment.gh.feature.verification.domain.VerificationException
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCase
import org.mypayment.gh.feature.verification.presentation.VerificationEffect
import org.mypayment.gh.feature.verification.presentation.VerificationIntent
import org.mypayment.gh.feature.verification.presentation.VerificationViewModel
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.code_expired
import paymentapp.core.designsystem.generated.resources.enter_six_digit_code
import paymentapp.core.designsystem.generated.resources.invalid_code
import paymentapp.core.designsystem.generated.resources.new_code_sent
import paymentapp.core.designsystem.generated.resources.service_unavailable
import paymentapp.core.designsystem.generated.resources.too_many_attempts
import paymentapp.core.designsystem.generated.resources.too_many_requests
import paymentapp.core.designsystem.generated.resources.verification_failed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VerificationViewModelTest : ViewModelTest() {

    private val users = InMemoryUserStore()
    private var verifyResult: ApiResult<VerificationResultDomainModel> =
        ApiResult.Success(VerificationResultDomainModel(VerificationFlow.LOGIN))
    private var resendResult: ApiResult<SendVerificationCodeDomainModel> =
        ApiResult.Success(SendVerificationCodeDomainModel("+233241234567"))

    private fun viewModel() = VerificationViewModel(
        verifyCode = object : VerifyCodeUseCase {
            override suspend fun invoke(phoneNumber: String, code: String, requestId: String) = verifyResult
        },
        sendVerificationCodeUseCase = SendVerificationCodeUseCase { resendResult },
        userStore = users
    ).apply { sendIntent(VerificationIntent.Initialize("+233241234567")) }

    private fun VerificationViewModel.submit(code: String = "123456") {
        sendIntent(VerificationIntent.CodeChanged(code))
        sendIntent(VerificationIntent.Submit)
    }

    @Test
    fun `code keeps six digits only`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(VerificationIntent.CodeChanged("12a34567"))

        assertEquals("123456", viewModel.state.value.verificationCode)
    }

    @Test
    fun `short code is rejected and the error can be cleared`() = runTest {
        val viewModel = viewModel()

        viewModel.submit("123")
        assertEquals(UiText.of(Res.string.enter_six_digit_code), viewModel.state.value.error)

        viewModel.sendIntent(VerificationIntent.ClearError)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `hiding the dialog clears the error`() = runTest {
        val viewModel = viewModel()
        viewModel.submit("1")

        viewModel.sendIntent(VerificationIntent.HideDialog)

        assertNull(viewModel.state.value.error)
        assertFalse(viewModel.state.value.showErrorDialog)
    }

    @Test
    fun `login saves the user and opens the dashboard`() = runTest {
        verifyResult = ApiResult.Success(
            VerificationResultDomainModel(
                flow = VerificationFlow.LOGIN,
                phoneNumber = "+31612345678",
                user = UserInfoDomainModel(firstName = "Ama", lastName = "Mensah")
            )
        )
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.submit()

        assertEquals("+31612345678", users.getPhone())
        assertEquals("Ama", users.getFirstName())
        assertEquals("Mensah", users.getLastName())
        assertEquals(listOf<VerificationEffect>(VerificationEffect.NavigateToDashboard), effects)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `login without a returned number saves the typed one`() = runTest {
        viewModel().submit()

        assertEquals("+233241234567", users.getPhone())
        assertNull(users.getFirstName())
    }

    @Test
    fun `new user is sent to complete signup`() = runTest {
        verifyResult = ApiResult.Success(
            VerificationResultDomainModel(flow = VerificationFlow.SIGNUP, signupTicket = "ticket")
        )
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.submit()

        assertEquals(
            listOf<VerificationEffect>(VerificationEffect.NavigateToCompleteSignup("ticket", "+233241234567")),
            effects
        )
    }

    @Test
    fun `signup uses the returned number and tolerates a missing ticket`() = runTest {
        verifyResult = ApiResult.Success(
            VerificationResultDomainModel(flow = VerificationFlow.SIGNUP, phoneNumber = "+1")
        )
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.submit()

        assertEquals(listOf<VerificationEffect>(VerificationEffect.NavigateToCompleteSignup("", "+1")), effects)
    }

    @Test
    fun `each business error shows its own text`() = runTest {
        val cases = listOf(
            VerificationException.InvalidVerificationCode(attemptsRemaining = 2) to Res.string.invalid_code,
            VerificationException.VerificationCodeExpired() to Res.string.code_expired,
            VerificationException.TooManyAttempts() to Res.string.too_many_attempts,
            VerificationException.RateLimitExceeded() to Res.string.too_many_requests,
            VerificationException.ServiceUnavailable() to Res.string.service_unavailable,
            VerificationException.AccountSuspended() to Res.string.verification_failed
        )
        val viewModel = viewModel()

        cases.forEach { (error, text) ->
            verifyResult = ApiResult.Error(error)
            viewModel.submit()

            assertEquals(UiText.of(text), viewModel.state.value.error)
            assertEquals(2, viewModel.state.value.attemptsRemaining)
            assertFalse(viewModel.state.value.loading)
        }
    }

    @Test
    fun `resend clears the code and confirms`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()
        viewModel.sendIntent(VerificationIntent.CodeChanged("123"))

        viewModel.sendIntent(VerificationIntent.ResendCode)

        assertTrue(viewModel.state.value.resendSuccess)
        assertFalse(viewModel.state.value.resendLoading)
        assertEquals("", viewModel.state.value.verificationCode)
        assertEquals(
            listOf<VerificationEffect>(VerificationEffect.ShowResendSuccess(UiText.of(Res.string.new_code_sent))),
            effects
        )
    }

    @Test
    fun `failed resend becomes a common effect`() = runTest {
        resendResult = ApiResult.Error(AppException.Network())
        val viewModel = viewModel()
        val effects = viewModel.commonEffect.record()

        viewModel.sendIntent(VerificationIntent.ResendCode)

        assertEquals(listOf<CommonEffect>(CommonEffect.NetworkIssue), effects)
        assertFalse(viewModel.state.value.resendLoading)
    }
}
