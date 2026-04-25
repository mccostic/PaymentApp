package org.mypayment.gh.feature.request.presentation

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
    val error: String? = null,
    val success: Boolean = false,
    val successMessage: String? = null
)

sealed interface PublicPayEffect {
    data class ShowSuccess(val message: String) : PublicPayEffect
    object NavigateBack : PublicPayEffect
}
