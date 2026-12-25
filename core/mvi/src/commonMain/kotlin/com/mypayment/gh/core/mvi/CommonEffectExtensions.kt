package com.mypayment.gh.core.mvi

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.error_access_denied
import paymentapp.core.designsystem.generated.resources.error_authentication
import paymentapp.core.designsystem.generated.resources.error_network
import paymentapp.core.designsystem.generated.resources.error_not_found
import paymentapp.core.designsystem.generated.resources.error_server
import paymentapp.core.designsystem.generated.resources.error_unknown
import com.mypayment.gh.core.designsystem.UiText

/** Text for the error dialog, or null if the effect is not an error. */
fun CommonEffect.toUserMessage(): UiText? = when (this) {
    is CommonEffect.AccessDenied -> UiText.orElse(message, Res.string.error_access_denied)
    is CommonEffect.NotFound     -> UiText.orElse(message, Res.string.error_not_found)
    is CommonEffect.ServerIssue  -> message?.let { UiText.Dynamic(it) } ?: UiText.of(Res.string.error_server, code)
    is CommonEffect.Unauthorised -> UiText.orElse(message, Res.string.error_authentication)
    CommonEffect.NetworkIssue    -> UiText.of(Res.string.error_network)
    CommonEffect.ParsingIssue,
    CommonEffect.UnknownIssue    -> UiText.of(Res.string.error_unknown)
    CommonEffect.NavigateToLogin -> null
}
