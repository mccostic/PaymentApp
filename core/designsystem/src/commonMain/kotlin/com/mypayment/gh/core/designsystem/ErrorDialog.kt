package com.mypayment.gh.core.designsystem

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.error
import paymentapp.core.designsystem.generated.resources.ok
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLinkColors.Green400

@Composable
fun ErrorDialog(
    title: String = stringResource(Res.string.error),
    message: String,
    showDialog: Boolean= false,
    onDismiss: () -> Unit
) {
    if(showDialog) {
        AlertDialog(
            onDismissRequest = { /* Do nothing */ },
            confirmButton = {
                MLPrimaryButton(
                    text = stringResource(Res.string.ok),
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                )
            },
            title = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        textAlign = TextAlign.Center,
                        style = MLinkTypography.Heading4
                    )
                }
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = message,
                        textAlign = TextAlign.Center,
                        style = MLinkTypography.BodySmall
                    )
                }
            },
            shape = MLinkShapes.Large
        )
    }
}
