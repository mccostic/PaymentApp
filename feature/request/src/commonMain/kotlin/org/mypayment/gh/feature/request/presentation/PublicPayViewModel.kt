package org.mypayment.gh.feature.request.presentation

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.request.domain.PublicPayRepository
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.amount_required
import paymentapp.core.designsystem.generated.resources.error_something_wrong
import paymentapp.core.designsystem.generated.resources.payment_initiated
import paymentapp.core.designsystem.generated.resources.payment_initiated_successfully

class PublicPayViewModel(
    private val publicPayRepository: PublicPayRepository
) : MviViewModel<PublicPayIntent, PublicPayState, PublicPayEffect>(
    initialState = PublicPayState()
) {

    override suspend fun handleIntent(intent: PublicPayIntent) {
        when (intent) {
            is PublicPayIntent.LoadPayment -> loadPayment(intent.token)
            is PublicPayIntent.UpdatePayerPhone -> setState { copy(payerPhone = intent.phone, error = null) }
            is PublicPayIntent.UpdateAmount -> setState { copy(amount = intent.amount, error = null) }
            PublicPayIntent.InitiatePayment -> initiatePayment()
        }
    }

    private fun loadPayment(token: String) {
        setState { copy(token = token, loading = true, error = null) }
        launchApi(
            call = { publicPayRepository.getPaymentDetails(token) },
            onSuccess = { details ->
                setState { copy(details = details, loading = false) }
            }
        ).invokeOnCompletion { setState { copy(loading = false) } }
    }

    private fun initiatePayment() {
        val s = state.value
        val details = s.details ?: return

        if (details.payerSetsAmount && s.amount.isBlank()) {
            setState { copy(error = UiText.of(Res.string.amount_required)) }
            return
        }

        setState { copy(initiating = true, error = null) }
        launchApi(
            call = {
                publicPayRepository.initiatePayment(
                    token = s.token,
                    payerPhone = s.payerPhone.ifBlank { null },
                    amount = s.amount.toFloatOrNull()
                )
            },
            onSuccess = { result ->
                setState { copy(initiating = false, success = true, successMessage = UiText.orElse(result.message, Res.string.payment_initiated)) }
                postEffect(PublicPayEffect.ShowSuccess(UiText.orElse(result.message, Res.string.payment_initiated_successfully)))
            }
        ).invokeOnCompletion { setState { copy(initiating = false) } }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, initiating = false, error = UiText.orElse(e.message, Res.string.error_something_wrong)) }
    }
}
