package auth

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.mypayment.gh.feature.auth.presentation.PhoneCountry
import org.mypayment.gh.feature.auth.presentation.PhoneNumberIntent
import org.mypayment.gh.feature.auth.presentation.PhoneNumberViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DetectedCountryTest {

    private val lookup = CompletableDeferred<String?>()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = PhoneNumberViewModel(FakeSendVerificationCodeUseCase()) { lookup.await() }

    @Test
    fun `detected country is selected`() = runTest {
        val viewModel = viewModel()
        lookup.complete("NL")

        assertEquals(PhoneCountry.NETHERLANDS, viewModel.state.value.country)
    }

    @Test
    fun `Ghana stays for an unknown or unsupported country`() = runTest {
        val viewModel = viewModel()
        lookup.complete("US")

        assertEquals(PhoneCountry.GHANA, viewModel.state.value.country)
    }

    @Test
    fun `a late answer does not override the user's choice`() = runTest {
        val viewModel = viewModel()
        viewModel.sendIntent(PhoneNumberIntent.CountrySelected(PhoneCountry.CANADA))
        lookup.complete("NL")

        assertEquals(PhoneCountry.CANADA, viewModel.state.value.country)
    }
}
