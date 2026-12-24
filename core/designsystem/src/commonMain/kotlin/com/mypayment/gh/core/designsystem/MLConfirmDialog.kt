package com.mypayment.gh.core.designsystem

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.cancel
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/** Asks the user to confirm an action that is hard to undo. */
@Composable
fun MLConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = stringResource(Res.string.cancel),
    isDestructive: Boolean = true
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MLinkTypography.Heading4) },
        text = { Text(text = message, style = MLinkTypography.Body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    style = MLinkTypography.Button,
                    color = if (isDestructive) MLinkColors.Red600 else MLinkColors.Green600
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissText, style = MLinkTypography.Button, color = MaterialTheme.colorScheme.onSurface)
            }
        },
        shape = MLinkShapes.Large
    )
}
