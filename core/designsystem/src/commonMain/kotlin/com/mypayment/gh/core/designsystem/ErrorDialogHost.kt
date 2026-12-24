package com.mypayment.gh.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.Flow

/**
 * Collects [events] and shows an [ErrorDialog] for each one that [messageOf] turns into text.
 */
@Composable
fun <T> ErrorDialogHost(
    events: Flow<T>,
    messageOf: (T) -> String?
) {
    var message by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(events) {
        events.collect { event -> messageOf(event)?.let { message = it } }
    }

    ErrorDialog(
        title = "Sorry!",
        message = message.orEmpty(),
        showDialog = message != null,
        onDismiss = { message = null }
    )
}
