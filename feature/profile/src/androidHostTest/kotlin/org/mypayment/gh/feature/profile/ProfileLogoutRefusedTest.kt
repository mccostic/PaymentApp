package org.mypayment.gh.feature.profile

import com.mypayment.gh.core.designsystem.InMemoryThemeStore
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.InMemoryUserStore
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.auth.domain.LogoutUseCase
import org.mypayment.gh.feature.profile.presentation.ProfileIntent
import org.mypayment.gh.feature.profile.presentation.ProfileViewModel
import kotlin.test.Test
import kotlin.test.assertFalse

private class Refused : BusinessException(feature = "profile")

class ProfileLogoutRefusedTest : ViewModelTest() {

    @Test
    fun `refused logout stops the spinner`() = runTest {
        val logout = mockk<LogoutUseCase>()
        coEvery { logout.invoke() } returns ApiResult.Error(Refused())
        val viewModel = ProfileViewModel(logout, InMemoryUserStore(), InMemoryThemeStore())

        viewModel.sendIntent(ProfileIntent.Logout)

        assertFalse(viewModel.state.value.isLoggingOut)
    }
}
