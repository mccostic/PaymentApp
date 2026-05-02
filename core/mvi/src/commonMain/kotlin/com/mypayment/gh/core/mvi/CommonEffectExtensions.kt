package com.mypayment.gh.core.mvi


fun CommonEffect.toUserMessage(): String? = when (this) {
    is CommonEffect.ServerIssue  -> "Invalid credentials!"
    is CommonEffect.NetworkIssue -> "Network Error!"
    is CommonEffect.Unauthorised -> "Authentication Error!"
    else -> "Something went wrong! \nPlease try again!"
}