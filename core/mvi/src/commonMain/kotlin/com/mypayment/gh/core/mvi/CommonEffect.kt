package com.mypayment.gh.core.mvi

sealed interface CommonEffect {
    data class AccessDenied(val message: String? = null) : CommonEffect
    data class NotFound(val message: String? = null) : CommonEffect
    object NavigateToLogin : CommonEffect
    object NetworkIssue : CommonEffect            // “Check your connection”
    data class ServerIssue(val code: Int, val message: String? = null) : CommonEffect
    object ParsingIssue : CommonEffect
    object UnknownIssue : CommonEffect
    data class Unauthorised(val message: String? = null) : CommonEffect
}