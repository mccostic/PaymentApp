package auth

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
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
        viewModel = PhoneNumberViewModel(fakeUseCase, detectCountry = { null })
    }

    @Test
    fun `successful submit emits navigation effect`() = runTest {
        viewModel.sendIntent(
            PhoneNumberIntent.PhoneNumberChanged("0241234567")
        )
        viewModel.sendIntent(PhoneNumberIntent.Submit)

        val effect = viewModel.effect.first()

        assertTrue(effect is PhoneNumberEffect.NavigateToVerification)
        effect as PhoneNumberEffect.NavigateToVerification

        assertEquals("+233241234567", effect.phoneNumber)
    }
}
