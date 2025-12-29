package org.mypayment.gh.feature.account.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLBottomSheetTextItem
import com.mypayment.gh.core.designsystem.MLGradientBackground
import com.mypayment.gh.core.designsystem.MLIconCircle
import com.mypayment.gh.core.designsystem.MLOutlinedButton
import com.mypayment.gh.core.designsystem.MLPrimaryButton
import com.mypayment.gh.core.designsystem.MLSingleSelectBottomSheet
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.SelectableItem
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountScreen(
    state: AddAccountState,
    commonEffect: Flow<CommonEffect>,
    action: (AddAccountIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Handle common effects
    LaunchedEffect(Unit) {
        commonEffect.collect { effect ->
            when (effect) {
                is CommonEffect.Toast -> println("Toast: ${effect.message}")
                is CommonEffect.NetworkIssue -> println("Network issue")
                else -> {}
            }
        }
    }
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val providerName = if (state.accountType == AccountTypeSelection.BANK) "bank" else "mobile money provider"

    MLGradientBackground {
        Column(
            modifier = modifier.fillMaxSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                ) {
                    focusManager.clearFocus()
                }
        ) {
            // Top App Bar
            TopAppBar(
                title = {
                    Text(
                        text = "Add Account",
                        style = MLinkTypography.Heading3,
                        color = MLinkColors.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = MLinkIcons.ArrowLeft(),
                            contentDescription = "Back",
                            tint = MLinkColors.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(MLinkSpacing.Large),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon
                MLIconCircle(
                    size = 80.dp,
                    backgroundColor = MLinkColors.White
                ) {
                    Icon(
                        painter = MLinkIcons.CreditCard(),
                        contentDescription = "Account",
                        tint = MLinkColors.Green500,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(MLinkSpacing.Large))

                Text(
                    text = when {
                        state.accountType == AccountTypeSelection.NONE -> "Choose account type"
                        state.selectedProvider == null -> "Select provider"
                        else -> "Enter account details"
                    },
                    style = MLinkTypography.Heading2.copy(color = MLinkColors.White),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                Text(
                text = when {
                    state.accountType == AccountTypeSelection.NONE -> "Where should payments be sent?"
                    state.selectedProvider == null -> "Choose your $providerName"
                    else -> "Enter your account number"
                },
                style = MLinkTypography.Body.copy(color = MLinkColors.Green100),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(MLinkSpacing.XXLarge))

                // Content based on state
                when {
                    state.accountType == AccountTypeSelection.NONE -> {
                        AccountTypeSelectionContent(
                            onSelectBank = {
                                action(AddAccountIntent.SelectAccountType(AccountTypeSelection.BANK))
                            },
                            onSelectMobileMoney = {
                                action(AddAccountIntent.SelectAccountType(AccountTypeSelection.MOBILE_MONEY))
                            }
                        )
                    }

                    state.selectedProvider == null -> {
                        Text(
                            text = "Select a provider",
                            style = MLinkTypography.Body.copy(color = MLinkColors.White)
                        )
                    }

                    else -> {
                        AccountNumberEntryContent(
                            provider = state.selectedProvider,
                            accountType = state.accountType,
                            accountNumber = state.accountNumber,
                            loading = state.loading,
                            error = state.error,
                            onAccountNumberChange = {
                                action(AddAccountIntent.UpdateAccountNumber(it))
                            },
                            onChangeProvider = {
                                action(AddAccountIntent.ShowProviderSheet)
                            },
                            onChangeAccountType = {
                                action(AddAccountIntent.ShowAccountTypeSheet)
                            },
                            onSubmit = {
                                action(AddAccountIntent.SubmitAccount)
                            }
                        )
                    }
                }
            }
        }
    }

    // Provider Selection Bottom Sheet
    if (state.showProviderSheet) {
        MLSingleSelectBottomSheet(
            title = if (state.accountType == AccountTypeSelection.BANK) "Select Bank" else "Select Mobile Money Provider",
            items = state.providers.map { SelectableProvider(it) },
            onItemSelected = { provider ->
                action(AddAccountIntent.SelectProvider(provider.provider))
            },
            onDismiss = {
                action(AddAccountIntent.HideProviderSheet)
            },
            itemContent = { provider ->
                MLBottomSheetTextItem(
                    text = provider.displayName,
                    color = provider.provider.color
                )
            }
        )
    }

    // Account Type Change Sheet
    if (state.showAccountTypeSheet) {
        MLSingleSelectBottomSheet(
            title = "Change account type",
            items = listOf(
                SelectableAccountType(
                    id = "bank",
                    name = "Bank Account",
                    type = AccountTypeSelection.BANK
                ),
                SelectableAccountType(
                    id = "mobile",
                    name = "Mobile Money",
                    type = AccountTypeSelection.MOBILE_MONEY
                )
            ),
            onItemSelected = { type ->
                action(AddAccountIntent.HideAccountTypeSheet)
                if (state.accountType != type.type) {
                    action(AddAccountIntent.SelectAccountType(type.type))
                }
            },
            onDismiss = {
                action(AddAccountIntent.HideAccountTypeSheet)
            },
            itemContent = { type ->
                MLBottomSheetTextItem(text = type.displayName)
            }
        )
    }
}

@Composable
private fun AccountTypeSelectionContent(
    onSelectBank: () -> Unit,
    onSelectMobileMoney: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
    ) {
        MLOutlinedButton(
            text = "Bank Account",
            onClick = onSelectBank,
            icon = {
                Icon(
                    painter = MLinkIcons.CreditCard(),
                    contentDescription = null,
                    tint = MLinkColors.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        )

        MLOutlinedButton(
            text = "Mobile Money",
            onClick = onSelectMobileMoney,
            icon = {
                Icon(
                    painter = MLinkIcons.Mobile(),
                    contentDescription = null,
                    tint = MLinkColors.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        )
    }
}

@Composable
private fun AccountNumberEntryContent(
    provider: Provider,
    accountType: AccountTypeSelection,
    accountNumber: String,
    loading: Boolean,
    error: String?,
    onAccountNumberChange: (String) -> Unit,
    onChangeProvider: () -> Unit,
    onChangeAccountType: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
    ) {
        // Selected Provider Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MLinkColors.White.copy(alpha = 0.15f),
                    shape = MLinkShapes.Medium
                )
                .clickable(onClick = onChangeProvider)
                .padding(MLinkSpacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MLinkSpacing.Small)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(color = provider.color, shape = MLinkShapes.Small)
                    )
                    Column {
                        Text(
                            text = provider.name,
                            style = MLinkTypography.BodyLarge.copy(color = MLinkColors.White)
                        )
                        Text(
                            text = if (accountType == AccountTypeSelection.BANK) "Bank Account" else "Mobile Money",
                            style = MLinkTypography.Caption.copy(color = MLinkColors.Green100)
                        )
                    }
                }
                Text(
                    text = "Change",
                    style = MLinkTypography.BodySmall.copy(color = MLinkColors.White),
                    modifier = Modifier
                        .background(
                            color = MLinkColors.White.copy(alpha = 0.2f),
                            shape = MLinkShapes.Small
                        )
                        .padding(horizontal = MLinkSpacing.Small, vertical = 4.dp)
                )
            }
        }

        // Change Account Type Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MLinkColors.White.copy(alpha = 0.15f),
                    shape = MLinkShapes.Medium
                )
                .clickable(onClick = onChangeAccountType)
                .padding(MLinkSpacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Want to change the account type?",
                    style = MLinkTypography.BodyLarge.copy(color = MLinkColors.White)
                )
                Text(
                    text = "Change",
                    style = MLinkTypography.BodySmall.copy(color = MLinkColors.White),
                    modifier = Modifier
                        .background(
                            color = MLinkColors.White.copy(alpha = 0.2f),
                            shape = MLinkShapes.Small
                        )
                        .padding(horizontal = MLinkSpacing.Small, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.Small))

        // Account Number Input
        MLTextField(
            value = accountNumber,
            onValueChange = onAccountNumberChange,
            placeholder = if (accountType == AccountTypeSelection.BANK) "Account number" else "Mobile money number",
            keyboardType = KeyboardType.Number,
            maxLength = 15,
            onWhiteBackground = false,
            enabled = !loading,
            leadingIcon = {
                Icon(
                    painter = if (accountType == AccountTypeSelection.BANK) MLinkIcons.CreditCard() else MLinkIcons.Mobile(),
                    contentDescription = null,
                    tint = MLinkColors.Gray400,
                    modifier = Modifier.size(20.dp)
                )
            }
        )

        // Helper/Error Text
        if (error != null) {
            Text(
                text = error,
                style = MLinkTypography.BodySmall.copy(color = MLinkColors.Red500)
            )
        } else {
            Text(
                text = if (accountType == AccountTypeSelection.BANK) {
                    "Enter your bank account number"
                } else {
                    "Enter your mobile money number (e.g., 0241234567)"
                },
                style = MLinkTypography.BodySmall.copy(color = MLinkColors.Green100)
            )
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.Medium).weight(1f))

        // Submit Button
        MLPrimaryButton(
            text = if (loading) "Adding..." else "Add account",
            onClick = onSubmit,
            enabled = !loading && accountNumber.length >= 10
        )

        Spacer(modifier = Modifier.height(MLinkSpacing.Large))
    }
}

// Helper classes for bottom sheet
private data class SelectableProvider(val provider: Provider) : SelectableItem {
    override val id: String get() = provider.id
    override val displayName: String get() = provider.name
}

private data class SelectableAccountType(
    override val id: String,
    val name: String,
    val type: AccountTypeSelection
) : SelectableItem {
    override val displayName: String get() = name
}
