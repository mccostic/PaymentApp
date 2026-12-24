package com.mypayment.gh.core.mvi

/** Text for the error dialog, or null if the effect is not an error. */
fun CommonEffect.toUserMessage(): String? = when (this) {
    is CommonEffect.Toast        -> message
    is CommonEffect.ServerIssue  -> message ?: "Server error ($code). Please try again."
    is CommonEffect.Unauthorised -> message ?: "Authentication error. Please sign in again."
    CommonEffect.NetworkIssue    -> "Network error. Please check your connection."
    CommonEffect.ParsingIssue,
    CommonEffect.UnknownIssue    -> "Something went wrong. Please try again."
    CommonEffect.NavigateToLogin -> null
}
