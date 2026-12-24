package org.mypayment.gh.feature.request.presentation

import com.mypayment.gh.core.designsystem.UiText
import org.mypayment.gh.feature.request.domain.PublicPaymentDetails

sealed interface PublicPayIntent {
    data class LoadPayment(val token: String) : PublicPayIntent
    data class UpdatePayerPhone(val phone: String) : PublicPayIntent
    data class UpdateAmount(val amount: String) : PublicPayIntent
    object InitiatePayment : PublicPayIntent
}

data class PublicPayState(
    val token: String = "",
    val details: PublicPaymentDetails? = null,
    val payerPhone: String = "",
    val amount: String = "",
    val loading: Boolean = false,
    val initiating: Boolean = false,
    val error: UiText? = null,
    val success: Boolean = false,
    val successMessage: UiText? = null
)

sealed interface PublicPayEffect {
    data class ShowSuccess(val message: UiText) : PublicPayEffect
    object NavigateBack : PublicPayEffect
}
