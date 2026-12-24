package com.mypayment.gh.core.designsystem

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * Text for the user that has not been translated yet. ViewModels use it to name a string
 * without needing to know the device's language.
 */
sealed interface UiText {

    /** Text that is shown as it is, such as a message from the server. */
    data class Dynamic(val value: String) : UiText

    /** A string resource. Arguments that are themselves [UiText] are translated too. */
    data class Resource(val resource: StringResource, val args: List<Any> = emptyList()) : UiText

    /** For use outside composition. */
    suspend fun resolve(): String = when (this) {
        is Dynamic -> value
        is Resource -> getString(resource, *args.map { if (it is UiText) it.resolve() else it }.toTypedArray())
    }

    companion object {
        fun of(resource: StringResource, vararg args: Any): UiText = Resource(resource, args.toList())

        /** [message] if there is one, otherwise the [fallback] string. */
        fun orElse(message: String?, fallback: StringResource): UiText =
            if (message.isNullOrBlank()) Resource(fallback) else Dynamic(message)
    }
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource ->
        stringResource(resource, *args.map { if (it is UiText) it.asString() else it }.toTypedArray())
}
