package com.mypayment.gh.core.mvi

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.BusinessException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.error_access_denied
import paymentapp.core.designsystem.generated.resources.error_authentication
import paymentapp.core.designsystem.generated.resources.error_network
import paymentapp.core.designsystem.generated.resources.error_not_found
import paymentapp.core.designsystem.generated.resources.error_server
import paymentapp.core.designsystem.generated.resources.error_unknown
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private class Refused : BusinessException(feature = "test")

private class TestViewModel : MviViewModel<suspend TestViewModel.() -> Unit, Int, String>(0) {
    val businessErrors = mutableListOf<BusinessException>()

    override suspend fun handleIntent(intent: suspend TestViewModel.() -> Unit) = intent()
    override fun onBusinessError(e: BusinessException) {
        businessErrors.add(e)
    }

    fun increment() = setState { this + 1 }
    fun emit(effect: String) = postEffect(effect)
    fun fail(error: Throwable) {
        launchGuarded { throw error }
    }

    fun <T> call(result: ApiResult<T>, onSuccess: (T) -> Unit) {
        launchApi({ result }, onSuccess)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MviViewModelTest {

    private val common = mutableListOf<CommonEffect>()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = TestViewModel().also { viewModel ->
        CoroutineScope(Dispatchers.Unconfined).launch { viewModel.commonEffect.collect { common.add(it) } }
    }

    @Test
    fun `intents update state and post effects`() = runTest {
        val viewModel = viewModel()
        val effects = mutableListOf<String>()
        CoroutineScope(Dispatchers.Unconfined).launch { viewModel.effect.collect { effects.add(it) } }

        viewModel.sendIntent { increment() }
        viewModel.sendIntent { emit("done") }

        assertEquals(1, viewModel.state.value)
        assertEquals(listOf("done"), effects)
    }

    @Test
    fun `successful call is delivered`() = runTest {
        var value = ""

        viewModel().call(ApiResult.Success("ok")) { value = it }

        assertEquals("ok", value)
    }

    @Test
    fun `each failure becomes its effect`() = runTest {
        val viewModel = viewModel()
        listOf(
            AppException.Unauthorized(serverMessage = "a"),
            AppException.Forbidden(serverMessage = "b"),
            AppException.NotFound(serverMessage = "c"),
            AppException.Network(),
            AppException.Server(500),
            AppException.Parsing(),
            AppException.Unknown()
        ).forEach { viewModel.call<Unit>(ApiResult.Error(it)) {} }

        assertEquals(
            listOf(
                CommonEffect.Unauthorised("a"),
                CommonEffect.AccessDenied("b"),
                CommonEffect.NotFound("c"),
                CommonEffect.NetworkIssue,
                CommonEffect.ServerIssue(500, null),
                CommonEffect.ParsingIssue,
                CommonEffect.UnknownIssue
            ),
            common
        )
    }

    @Test
    fun `business errors go to the view model`() = runTest {
        val viewModel = viewModel()
        val error = Refused()

        viewModel.call<Unit>(ApiResult.Error(error)) {}

        assertEquals(listOf<BusinessException>(error), viewModel.businessErrors)
    }

    @Test
    fun `thrown errors are handled and cancellation is ignored`() = runTest {
        val viewModel = viewModel()

        viewModel.fail(AppException.Network())
        viewModel.fail(IllegalStateException("boom"))
        viewModel.fail(CancellationException("stop"))

        assertEquals(listOf(CommonEffect.NetworkIssue, CommonEffect.UnknownIssue), common)
    }

    @Test
    fun `effects have user messages`() {
        assertEquals(UiText.Dynamic("m"), CommonEffect.AccessDenied("m").toUserMessage())
        assertEquals(UiText.of(Res.string.error_access_denied), CommonEffect.AccessDenied().toUserMessage())
        assertEquals(UiText.of(Res.string.error_not_found), CommonEffect.NotFound().toUserMessage())
        assertEquals(UiText.Dynamic("m"), CommonEffect.ServerIssue(500, "m").toUserMessage())
        assertEquals(UiText.of(Res.string.error_server, 500), CommonEffect.ServerIssue(500).toUserMessage())
        assertEquals(UiText.of(Res.string.error_authentication), CommonEffect.Unauthorised().toUserMessage())
        assertEquals(UiText.of(Res.string.error_network), CommonEffect.NetworkIssue.toUserMessage())
        assertEquals(UiText.of(Res.string.error_unknown), CommonEffect.ParsingIssue.toUserMessage())
        assertEquals(UiText.of(Res.string.error_unknown), CommonEffect.UnknownIssue.toUserMessage())
        assertNull(CommonEffect.NavigateToLogin.toUserMessage())
    }
}
