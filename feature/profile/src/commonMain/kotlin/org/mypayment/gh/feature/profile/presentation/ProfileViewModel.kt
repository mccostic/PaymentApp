package org.mypayment.gh.feature.profile.presentation

import com.mypayment.gh.core.designsystem.ThemePreference
import com.mypayment.gh.core.designsystem.ThemeStore
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.UserStore
import org.mypayment.gh.feature.auth.domain.LogoutUseCase

class ProfileViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val userStore: UserStore,
    private val themeStore: ThemeStore
) : MviViewModel<ProfileIntent, ProfileState, ProfileEffect>(
    initialState = ProfileState()
) {

    init {
        setState {
            copy(
                userPhone = userStore.getPhone(),
                userFirstName = userStore.getFirstName(),
                userLastName = userStore.getLastName(),
                themePreference = themeStore.preference
            )
        }
    }

    override suspend fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.SetTheme -> {
                themeStore.preference = intent.pref
                setState { copy(themePreference = intent.pref) }
            }
            ProfileIntent.Logout -> logout()
        }
    }

    private fun logout() {
        setState { copy(isLoggingOut = true) }
        launchApi(
            call = { logoutUseCase.invoke() },
            onSuccess = {
                setState { copy(isLoggingOut = false) }
                postEffect(ProfileEffect.NavigateToLogin)
            }
        ).invokeOnCompletion { setState { copy(isLoggingOut = false) } }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(isLoggingOut = false) }
    }
}
