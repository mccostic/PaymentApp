package auth
import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.auth.domain.SendVerificationException
import org.mypayment.gh.feature.auth.presentation.PhoneNumberEffect
import org.mypayment.gh.feature.auth.presentation.PhoneNumberIntent
import org.mypayment.gh.feature.auth.presentation.PhoneNumberViewModel
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhoneNumberViewModelTest {

    private lateinit var fakeUseCase: FakeSendVerificationCodeUseCase
    private lateinit var viewModel: PhoneNumberViewModel

    @BeforeTest
    fun setup() {
        fakeUseCase = FakeSendVerificationCodeUseCase()
        viewModel = PhoneNumberViewModel(fakeUseCase)
    }

/*    @Test
    fun `empty phone number shows validation error`() = runTest {
        viewModel.sendIntent(PhoneNumberIntent.Submit)

        val state = viewModel.state.value
        assertEquals("Phone number is required", state.error)
    }*/

   /* @Test
    fun `invalid phone number shows validation error`() = runTest {
        viewModel.sendIntent(
            PhoneNumberIntent.PhoneNumberChanged("123")
        )
        viewModel.sendIntent(PhoneNumberIntent.Submit)

        val state = viewModel.state.first()
        assertEquals("Please enter a valid phone number", state.error)
    }*/

    @Test
    fun `successful submit emits navigation effect`() = runTest {
        viewModel.sendIntent(
            PhoneNumberIntent.PhoneNumberChanged("0241234567")
        )
        viewModel.sendIntent(PhoneNumberIntent.Submit)

        val effect = viewModel.effect.first()

        assertTrue(effect is PhoneNumberEffect.NavigateToVerification)
        effect as PhoneNumberEffect.NavigateToVerification

        assertEquals("0241234567", effect.phoneNumber)
        assertEquals("req-123", effect.requestId)
    }

   /* @Test
    fun `business error updates state`() = runTest {
        fakeUseCase.result =
            ApiResult.Error(SendVerificationException.RateLimitExceeded())

        viewModel.sendIntent(
            PhoneNumberIntent.PhoneNumberChanged("0241234567")
        )
        viewModel.sendIntent(PhoneNumberIntent.Submit)

        val state = viewModel.state.value
        assertEquals(
            "Too many attempts. Please try again later",
            state.error
        )
    }*/
}
