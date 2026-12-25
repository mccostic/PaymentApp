package org.mypayment.gh.feature.profile

import com.mypayment.gh.core.designsystem.InMemoryThemeStore
import com.mypayment.gh.core.designsystem.ThemePreference
import com.mypayment.gh.core.network.InMemoryTokenStore
import com.mypayment.gh.core.network.InMemoryUserStore
import com.mypayment.gh.core.network.TokenRepositoryImpl
import io.ktor.client.HttpClient
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.auth.domain.LogoutUseCase
import org.mypayment.gh.feature.profile.presentation.ProfileEffect
import org.mypayment.gh.feature.profile.presentation.ProfileIntent
import org.mypayment.gh.feature.profile.presentation.ProfileViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ProfileViewModelTest : ViewModelTest() {

    private val users = InMemoryUserStore().apply { save("+1", "Ama", "Mensah") }
    private val themes = InMemoryThemeStore()

    private fun viewModel(http: HttpClient = mockClient { reply("{}") }) = ProfileViewModel(
        logoutUseCase = LogoutUseCase(http, "https://x", TokenRepositoryImpl(InMemoryTokenStore()), users),
        userStore = users,
        themeStore = themes
    )

    @Test
    fun `profile shows the stored user and theme`() = runTest {
        val state = viewModel().state.value

        assertEquals("+1", state.userPhone)
        assertEquals("Ama", state.userFirstName)
        assertEquals("Mensah", state.userLastName)
        assertEquals(ThemePreference.SYSTEM, state.themePreference)
    }

    @Test
    fun `theme choice is stored`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(ProfileIntent.SetTheme(ThemePreference.DARK))

        assertEquals(ThemePreference.DARK, themes.preference)
        assertEquals(ThemePreference.DARK, viewModel.state.value.themePreference)
    }

    @Test
    fun `logout opens the sign in screen`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(ProfileIntent.Logout)

        assertEquals(ProfileEffect.NavigateToLogin, viewModel.effect.first())
        assertFalse(viewModel.state.first { !it.isLoggingOut }.isLoggingOut)
    }

    @Test
    fun `failed logout stops the spinner`() = runTest {
        val viewModel = viewModel(mockClient { reply("{}", HttpStatusCode.InternalServerError) })
        val problem = viewModel.commonEffect

        viewModel.sendIntent(ProfileIntent.Logout)

        problem.first()
        assertFalse(viewModel.state.first { !it.isLoggingOut }.isLoggingOut)
    }
}
