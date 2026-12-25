package org.mypayment.gh.feature.verification

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.InMemoryUserStore
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.verification.domain.CompleteSignupResult
import org.mypayment.gh.feature.verification.domain.CompleteSignupUseCase
import org.mypayment.gh.feature.verification.domain.VerificationException
import org.mypayment.gh.feature.verification.presentation.CompleteSignupEffect
import org.mypayment.gh.feature.verification.presentation.CompleteSignupIntent
import org.mypayment.gh.feature.verification.presentation.CompleteSignupViewModel
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.first_name_required
import paymentapp.core.designsystem.generated.resources.last_name_required
import paymentapp.core.designsystem.generated.resources.signup_failed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class CompleteSignupViewModelTest : ViewModelTest() {

    private val users = InMemoryUserStore()
    private var result: ApiResult<CompleteSignupResult> = ApiResult.Success(CompleteSignupResult("token"))

    private fun viewModel() = CompleteSignupViewModel(
        completeSignupUseCase = object : CompleteSignupUseCase {
            override suspend fun invoke(signupTicket: String, firstName: String, lastName: String) = result
        },
        userStore = users
    ).apply { sendIntent(CompleteSignupIntent.Initialize("ticket", "+233241234567")) }

    private fun CompleteSignupViewModel.submit(first: String, last: String) {
        sendIntent(CompleteSignupIntent.FirstNameChanged(first))
        sendIntent(CompleteSignupIntent.LastNameChanged(last))
        sendIntent(CompleteSignupIntent.Submit)
    }

    @Test
    fun `both names are required`() = runTest {
        val viewModel = viewModel()

        viewModel.submit("", "Mensah")
        assertEquals(UiText.of(Res.string.first_name_required), viewModel.state.value.error)

        viewModel.submit("Ama", " ")
        assertEquals(UiText.of(Res.string.last_name_required), viewModel.state.value.error)
    }

    @Test
    fun `successful signup saves the user and opens the dashboard`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.submit("Ama", "Mensah")

        assertEquals("+233241234567", users.getPhone())
        assertEquals("Ama", users.getFirstName())
        assertEquals("Mensah", users.getLastName())
        assertEquals(listOf<CompleteSignupEffect>(CompleteSignupEffect.NavigateToDashboard), effects)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `business error is shown`() = runTest {
        result = ApiResult.Error(VerificationException.ServiceUnavailable())
        val viewModel = viewModel()

        viewModel.submit("Ama", "Mensah")

        assertEquals(UiText.of(Res.string.signup_failed), viewModel.state.value.error)
        assertFalse(viewModel.state.value.loading)
    }
}
