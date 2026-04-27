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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLBottomSheetTextItem
import com.mypayment.gh.core.designsystem.MLGreenButton
import com.mypayment.gh.core.designsystem.MLIconCircle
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
import org.mypayment.gh.feature.account.domain.model.Provider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountScreen(
    state: AddAccountState,
    commonEffect: Flow<CommonEffect>,
    action: (AddAccountIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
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

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add Account",
                        style = MLinkTypography.Heading3,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = MLinkIcons.ArrowLeft(),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (state.accountType != AccountTypeSelection.NONE && state.selectedProvider != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.background,
                    shadowElevation = 8.dp
                ) {
                    MLGreenButton(
                        text = if (state.loading) "Adding..." else "Add account",
                        onClick = { action(AddAccountIntent.SubmitAccount) },
                        enabled = !state.loading && state.accountNumber.length >= 10,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MLinkSpacing.Large, vertical = MLinkSpacing.Medium)
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .clickable(interactionSource = interactionSource, indication = null) {
                    focusManager.clearFocus()
                }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MLinkSpacing.Large, vertical = MLinkSpacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MLIconCircle(
                size = 80.dp,
                backgroundColor = MLinkColors.Green50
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
                style = MLinkTypography.Heading2,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(MLinkSpacing.Small))

            Text(
                text = when {
                    state.accountType == AccountTypeSelection.NONE -> "Where should payments be sent?"
                    state.selectedProvider == null -> "Choose your $providerName"
                    else -> "Enter your account number"
                },
                style = MLinkTypography.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(MLinkSpacing.XXLarge))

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
                        style = MLinkTypography.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                else -> {
                    AccountNumberEntryContent(
                        provider = state.selectedProvider,
                        accountType = state.accountType,
                        accountNumber = state.accountNumber,
                        loading = state.loading,
                        error = state.error,
                        onAccountNumberChange = { action(AddAccountIntent.UpdateAccountNumber(it)) },
                        onChangeProvider = { action(AddAccountIntent.ShowProviderSheet) },
                        onChangeAccountType = { action(AddAccountIntent.ShowAccountTypeSheet) }
                    )
                }
            }
        }
    }

    if (state.showProviderSheet) {
        MLSingleSelectBottomSheet(
            title = if (state.accountType == AccountTypeSelection.BANK) "Select Bank" else "Select Mobile Money Provider",
            items = state.providers.map { SelectableProvider(it) },
            onItemSelected = { provider -> action(AddAccountIntent.SelectProvider(provider.provider)) },
            onDismiss = { action(AddAccountIntent.HideProviderSheet) },
            itemContent = { provider -> MLBottomSheetTextItem(text = provider.displayName) }
        )
    }

    if (state.showAccountTypeSheet) {
        MLSingleSelectBottomSheet(
            title = "Change account type",
            items = listOf(
                SelectableAccountType("bank", "Bank Account", AccountTypeSelection.BANK),
                SelectableAccountType("mobile", "Mobile Money", AccountTypeSelection.MOBILE_MONEY)
            ),
            onItemSelected = { type ->
                action(AddAccountIntent.HideAccountTypeSheet)
                if (state.accountType != type.type) {
                    action(AddAccountIntent.SelectAccountType(type.type))
                }
            },
            onDismiss = { action(AddAccountIntent.HideAccountTypeSheet) },
            itemContent = { type -> MLBottomSheetTextItem(text = type.displayName) }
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
        AccountTypeCard(
            label = "Bank Account",
            description = "Link a bank account",
            icon = { Icon(painter = MLinkIcons.CreditCard(), contentDescription = null, tint = MLinkColors.Green500, modifier = Modifier.size(28.dp)) },
            iconBg = MLinkColors.Green50,
            onClick = onSelectBank
        )
        AccountTypeCard(
            label = "Mobile Money",
            description = "Link a mobile money wallet",
            icon = { Icon(painter = MLinkIcons.Mobile(), contentDescription = null, tint = MLinkColors.Yellow800, modifier = Modifier.size(28.dp)) },
            iconBg = MLinkColors.Yellow100,
            onClick = onSelectMobileMoney
        )
    }
}

@Composable
private fun AccountTypeCard(
    label: String,
    description: String,
    icon: @Composable () -> Unit,
    iconBg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MLinkShapes.Medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.MediumLarge),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MLinkTypography.Body,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MLinkTypography.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                painter = MLinkIcons.ArrowLeft(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp).let {
                    it // rotate handled via ArrowLeft pointing left → flip to right arrow
                }
            )
        }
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
    onChangeAccountType: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MLinkShapes.Medium,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            onClick = onChangeProvider
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.Medium),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = provider.name,
                        style = MLinkTypography.Body,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (accountType == AccountTypeSelection.BANK) "Bank Account" else "Mobile Money",
                        style = MLinkTypography.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .background(MLinkColors.Green50, shape = MLinkShapes.Small)
                        .padding(horizontal = MLinkSpacing.Small, vertical = 4.dp)
                ) {
                    Text(
                        text = "Change",
                        style = MLinkTypography.Caption,
                        fontWeight = FontWeight.Medium,
                        color = MLinkColors.Green600
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MLinkShapes.Medium,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            onClick = onChangeAccountType
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.Medium),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Want to change account type?",
                    style = MLinkTypography.Body,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .background(MLinkColors.Green50, shape = MLinkShapes.Small)
                        .padding(horizontal = MLinkSpacing.Small, vertical = 4.dp)
                ) {
                    Text(
                        text = "Change",
                        style = MLinkTypography.Caption,
                        fontWeight = FontWeight.Medium,
                        color = MLinkColors.Green600
                    )
                }
            }
        }

        MLTextField(
            value = accountNumber,
            onValueChange = onAccountNumberChange,
            placeholder = if (accountType == AccountTypeSelection.BANK) "Account number" else "Mobile money number",
            keyboardType = KeyboardType.Number,
            maxLength = 15,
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

        if (error != null) {
            Text(
                text = error,
                style = MLinkTypography.BodySmall,
                color = MLinkColors.Red500
            )
        } else {
            Text(
                text = if (accountType == AccountTypeSelection.BANK) {
                    "Enter your bank account number"
                } else {
                    "Enter your mobile money number (e.g., 0241234567)"
                },
                style = MLinkTypography.BodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
    }
}

private data class SelectableProvider(val provider: Provider) : SelectableItem {
    override val id: String get() = provider.id.toString()
    override val displayName: String get() = provider.name
}

private data class SelectableAccountType(
    override val id: String,
    val name: String,
    val type: AccountTypeSelection
) : SelectableItem {
    override val displayName: String get() = name
}
