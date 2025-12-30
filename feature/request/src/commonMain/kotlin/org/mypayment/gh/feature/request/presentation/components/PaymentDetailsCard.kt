package org.mypayment.gh.feature.request.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.*
import org.mypayment.gh.feature.account.domain.model.Account

@Composable
fun PaymentDetailsCard(
    amount: String,
    description: String,
    allowPayerAmount: Boolean,
    selectedAccount: Account,
    loading: Boolean,
    error: String?,
    onAmountChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTogglePayerAmount: (Boolean) -> Unit,
    onCreateRequest: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }

    MLCard(
        modifier = Modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            focusManager.clearFocus()
        }
    ) {
        Column(
            modifier = Modifier.padding(MLinkSpacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Payment request details",
                    style = MLinkTypography.BodyLarge,
                    color = MLinkColors.Gray900
                )
                Row(
                    modifier = Modifier
                        .background(
                            color = MLinkColors.Green50,
                            shape = MLinkShapes.Small
                        )
                        .padding(horizontal = MLinkSpacing.Small, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = MLinkIcons.Check(),
                        contentDescription = null,
                        tint = MLinkColors.Green500,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "To ${selectedAccount.displayName}",
                        style = MLinkTypography.Caption,
                        color = MLinkColors.Green500
                    )
                }
            }

            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

            MLTextField(
                value = description,
                onValueChange = onDescriptionChange,
                placeholder = "What's this for?",
                maxLength = 50
            )

            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = allowPayerAmount,
                    onCheckedChange = onTogglePayerAmount,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MLinkColors.Green500
                    )
                )
                Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                Text(
                    text = "Let payer enter amount",
                    style = MLinkTypography.Body,
                    color = MLinkColors.Gray700
                )
            }

            if (!allowPayerAmount) {
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
                MLTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    placeholder = "0.00",
                    keyboardType = KeyboardType.Decimal,
                    leadingIcon = {
                        Text(
                            text = "€",
                            style = MLinkTypography.BodyLarge,
                            color = MLinkColors.Gray400
                        )
                    }
                )
            }

            if (error != null) {
                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                Text(
                    text = error,
                    style = MLinkTypography.BodySmall,
                    color = MLinkColors.Red500
                )
            }

            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

            MLPrimaryButton(
                text = if (loading) "Creating..." else "Create request",
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 1.dp
                ),
                onClick = onCreateRequest,
                enabled = !loading && description.isNotBlank() &&
                        (allowPayerAmount || amount.isNotBlank())
            )
        }
    }
}