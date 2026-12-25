package org.mypayment.gh.feature.verification.presentation

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.first_name_required
import paymentapp.core.designsystem.generated.resources.last_name_required
import paymentapp.core.designsystem.generated.resources.signup_failed
import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.UserStore
import org.mypayment.gh.feature.verification.domain.CompleteSignupUseCase

class CompleteSignupViewModel(
    private val completeSignupUseCase: CompleteSignupUseCase,
    private val userStore: UserStore
) : MviViewModel<CompleteSignupIntent, CompleteSignupState, CompleteSignupEffect>(
    initialState = CompleteSignupState()
) {

    override suspend fun handleIntent(intent: CompleteSignupIntent) {
        when (intent) {
            is CompleteSignupIntent.Initialize -> setState {
                copy(signupTicket = intent.signupTicket, phoneNumber = intent.phoneNumber)
            }
            is CompleteSignupIntent.FirstNameChanged -> setState {
                copy(firstName = intent.value, error = null)
            }
            is CompleteSignupIntent.LastNameChanged -> setState {
                copy(lastName = intent.value, error = null)
            }
            CompleteSignupIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val s = state.value
        if (s.firstName.isBlank()) {
            setState { copy(error = UiText.of(Res.string.first_name_required)) }
            return
        }
        if (s.lastName.isBlank()) {
            setState { copy(error = UiText.of(Res.string.last_name_required)) }
            return
        }
        setState { copy(loading = true, error = null) }
        launchApi(
            call = { completeSignupUseCase.invoke(s.signupTicket, s.firstName, s.lastName) },
            onSuccess = {
                userStore.save(
                    phone = s.phoneNumber,
                    firstName = s.firstName,
                    lastName = s.lastName
                )
                setState { copy(loading = false) }
                postEffect(CompleteSignupEffect.NavigateToDashboard)
            }
        ).invokeOnCompletion { setState { copy(loading = false) } }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, error = UiText.orElse(e.message, Res.string.signup_failed)) }
    }
}
