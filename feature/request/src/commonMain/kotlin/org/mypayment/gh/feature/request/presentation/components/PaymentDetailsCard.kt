package org.mypayment.gh.feature.request.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLCard
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLIconButton
import com.mypayment.gh.core.designsystem.MLPrimaryButton
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType

@Composable
fun PaymentDetailsCard(
    accounts: List<Account>,
    selectedAccount: Account?,
    amount: String,
    description: String,
    allowPayerAmount: Boolean,
    loading: Boolean,
    error: String?,
    onSelectAccount: (Account?) -> Unit,
    onAddAccount: () -> Unit,
    onAmountChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTogglePayerAmount: (Boolean) -> Unit,
    onCreateRequest: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }

    // Expanded by default when nothing is selected; collapses once an account is chosen
    var accountsExpanded by remember { mutableStateOf(selectedAccount == null) }
    LaunchedEffect(selectedAccount) {
        if (selectedAccount != null) accountsExpanded = false
    }

    MLCard(
        modifier = Modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) { focusManager.clearFocus() }
    ) {
        Column(modifier = Modifier.padding(MLinkSpacing.Medium)) {

            // ── Account selector header ───────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedAccount != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = if (selectedAccount.type == AccountType.BANK) {
                                MLinkIcons.CreditCard()
                            } else {
                                MLinkIcons.Mobile()
                            },
                            contentDescription = null,
                            tint = MLinkColors.Green500,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                        Text(
                            text = selectedAccount.displayName,
                            style = MLinkTypography.BodyLarge,
                            color = MLinkColors.Gray900
                        )
                    }
                } else {
                    Text(
                        text = "Choose account to receive money",
                        style = MLinkTypography.BodyLarge,
                        color = MLinkColors.Gray900,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    MLIconButton(
                        onClick = onAddAccount,
                        backgroundColor = MLinkColors.Green500
                    ) {
                        Icon(
                            painter = MLinkIcons.Plus(),
                            contentDescription = "Add account",
                            tint = MLinkColors.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (selectedAccount != null) {
                        Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                        Icon(
                            painter = if (accountsExpanded) MLinkIcons.ArrowUp() else MLinkIcons.ArrowLeft(),
                            contentDescription = if (accountsExpanded) "Collapse" else "Expand",
                            tint = MLinkColors.Gray400,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { accountsExpanded = !accountsExpanded }
                        )
                    }
                }
            }

            // ── Account list (collapsible) ────────────────────────────────
            AnimatedVisibility(visible = accountsExpanded) {
                Column {
                    Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
                    if (accounts.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = MLinkSpacing.Medium),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = MLinkIcons.CreditCard(),
                                contentDescription = null,
                                tint = MLinkColors.Gray300,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                            Text(
                                text = "No accounts added yet",
                                style = MLinkTypography.Body,
                                color = MLinkColors.Gray500
                            )
                        }
                    } else {
                        accounts.forEach { account ->
                            AccountRow(
                                account = account,
                                selected = selectedAccount?.id == account.id,
                                onClick = {
                                    onSelectAccount(
                                        if (selectedAccount?.id == account.id) null else account
                                    )
                                }
                            )
                            Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                        }
                    }
                }
            }

            // ── Payment details (only when account selected) ──────────────
            if (selectedAccount != null) {
                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                MLHorizontalDivider()
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

                Text(
                    text = "Payment request details",
                    style = MLinkTypography.BodyLarge,
                    color = MLinkColors.Gray900
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

                MLTextField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    placeholder = "What's this for?",
                    maxLength = 50
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = allowPayerAmount,
                        onCheckedChange = onTogglePayerAmount,
                        colors = CheckboxDefaults.colors(checkedColor = MLinkColors.Green500)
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
}

@Composable
private fun AccountRow(
    account: Account,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = if (selected) MLinkColors.Green500 else MLinkColors.Gray200,
                shape = MLinkShapes.Medium
            )
            .background(
                color = if (selected) MLinkColors.Green50 else Color.Transparent,
                shape = MLinkShapes.Medium
            )
            .clickable(onClick = onClick)
            .padding(MLinkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = if (account.type == AccountType.BANK) {
                MLinkIcons.CreditCard()
            } else {
                MLinkIcons.Mobile()
            },
            contentDescription = null,
            tint = MLinkColors.Gray400,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
        Text(
            text = account.displayName,
            style = MLinkTypography.Body,
            color = MLinkColors.Gray900,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                painter = MLinkIcons.Check(),
                contentDescription = "Selected",
                tint = MLinkColors.Green500,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
