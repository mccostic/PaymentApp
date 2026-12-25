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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialogHost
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
import com.mypayment.gh.core.designsystem.asString
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.mvi.toUserMessage
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.mypayment.gh.feature.account.domain.model.Provider
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.account
import paymentapp.core.designsystem.generated.resources.account_number
import paymentapp.core.designsystem.generated.resources.add_account
import paymentapp.core.designsystem.generated.resources.add_account_title
import paymentapp.core.designsystem.generated.resources.adding
import paymentapp.core.designsystem.generated.resources.back
import paymentapp.core.designsystem.generated.resources.bank_account
import paymentapp.core.designsystem.generated.resources.bank_number_hint
import paymentapp.core.designsystem.generated.resources.change
import paymentapp.core.designsystem.generated.resources.change_account_type
import paymentapp.core.designsystem.generated.resources.choose_account_type
import paymentapp.core.designsystem.generated.resources.choose_your_bank
import paymentapp.core.designsystem.generated.resources.choose_your_momo_provider
import paymentapp.core.designsystem.generated.resources.enter_account_details
import paymentapp.core.designsystem.generated.resources.enter_your_account_number
import paymentapp.core.designsystem.generated.resources.link_bank_account
import paymentapp.core.designsystem.generated.resources.link_momo_wallet
import paymentapp.core.designsystem.generated.resources.mobile_money
import paymentapp.core.designsystem.generated.resources.momo_number
import paymentapp.core.designsystem.generated.resources.momo_number_hint
import paymentapp.core.designsystem.generated.resources.select_a_provider
import paymentapp.core.designsystem.generated.resources.select_bank
import paymentapp.core.designsystem.generated.resources.select_momo_provider
import paymentapp.core.designsystem.generated.resources.select_provider_title
import paymentapp.core.designsystem.generated.resources.want_to_change_type
import paymentapp.core.designsystem.generated.resources.where_should_payments_go

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountScreen(
    state: AddAccountState,
    commonEffect: Flow<CommonEffect>,
    action: (AddAccountIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isBank = state.accountType == AccountTypeSelection.BANK

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.add_account_title),
                        style = MLinkTypography.Heading3,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = MLinkIcons.ArrowLeft(),
                            contentDescription = stringResource(Res.string.back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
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
                .padding(horizontal = MLinkSpacing.Large, vertical = MLinkSpacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MLIconCircle(
                size = 80.dp,
                backgroundColor = MLinkColors.Green50
            ) {
                Icon(
                    painter = MLinkIcons.CreditCard(),
                    contentDescription = stringResource(Res.string.account),
                    tint = MLinkColors.Green500,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(MLinkSpacing.Large))

            Text(
                text = when {
                    state.accountType == AccountTypeSelection.NONE -> stringResource(Res.string.choose_account_type)
                    state.selectedProvider == null -> stringResource(Res.string.select_provider_title)
                    else -> stringResource(Res.string.enter_account_details)
                },
                style = MLinkTypography.Heading2,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(MLinkSpacing.Small))

            Text(
                text = when {
                    state.accountType == AccountTypeSelection.NONE -> stringResource(Res.string.where_should_payments_go)
                    state.selectedProvider == null -> if (isBank) {
                        stringResource(
                            Res.string.choose_your_bank
                        )
                    } else {
                        stringResource(Res.string.choose_your_momo_provider)
                    }
                    else -> stringResource(Res.string.enter_your_account_number)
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
                        text = stringResource(Res.string.select_a_provider),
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
                        error = state.error?.asString(),
                        onAccountNumberChange = { action(AddAccountIntent.UpdateAccountNumber(it)) },
                        onChangeProvider = { action(AddAccountIntent.ShowProviderSheet) },
                        onChangeAccountType = { action(AddAccountIntent.ShowAccountTypeSheet) },
                        onSubmit = { action(AddAccountIntent.SubmitAccount) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (state.showProviderSheet) {
        MLSingleSelectBottomSheet(
            title = if (state.accountType == AccountTypeSelection.BANK) {
                stringResource(
                    Res.string.select_bank
                )
            } else {
                stringResource(Res.string.select_momo_provider)
            },
            items = state.providers.map { SelectableProvider(it) },
            selectedId = state.selectedProvider?.id?.toString(),
            onItemSelected = { provider -> action(AddAccountIntent.SelectProvider(provider.provider)) },
            onDismiss = { action(AddAccountIntent.HideProviderSheet) }
        )
    }

    if (state.showAccountTypeSheet) {
        MLSingleSelectBottomSheet(
            title = stringResource(Res.string.change_account_type),
            items = listOf(
                SelectableAccountType("bank", Res.string.bank_account, AccountTypeSelection.BANK),
                SelectableAccountType("mobile", Res.string.mobile_money, AccountTypeSelection.MOBILE_MONEY)
            ),
            selectedId = if (state.accountType == AccountTypeSelection.BANK) "bank" else "mobile",
            onItemSelected = { type ->
                action(AddAccountIntent.HideAccountTypeSheet)
                if (state.accountType != type.type) {
                    action(AddAccountIntent.SelectAccountType(type.type))
                }
            },
            onDismiss = { action(AddAccountIntent.HideAccountTypeSheet) }
        )
    }

    ErrorDialogHost(events = commonEffect) { it.toUserMessage() }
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
            label = stringResource(Res.string.bank_account),
            description = stringResource(Res.string.link_bank_account),
            icon = { Icon(
                painter = MLinkIcons.CreditCard(),
                contentDescription = null,
                tint = MLinkColors.Green500,
                modifier = Modifier.size(28.dp)
            ) },
            iconBg = MLinkColors.Green50,
            onClick = onSelectBank
        )
        AccountTypeCard(
            label = stringResource(Res.string.mobile_money),
            description = stringResource(Res.string.link_momo_wallet),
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
    onChangeAccountType: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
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
                        text = if (accountType == AccountTypeSelection.BANK) {
                            stringResource(
                                Res.string.bank_account
                            )
                        } else {
                            stringResource(Res.string.mobile_money)
                        },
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
                        text = stringResource(Res.string.change),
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
                    text = stringResource(Res.string.want_to_change_type),
                    style = MLinkTypography.Body,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .background(MLinkColors.Green50, shape = MLinkShapes.Small)
                        .padding(horizontal = MLinkSpacing.Small, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.change),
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
            placeholder = if (accountType == AccountTypeSelection.BANK) {
                stringResource(
                    Res.string.account_number
                )
            } else {
                stringResource(Res.string.momo_number)
            },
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
                    stringResource(Res.string.bank_number_hint)
                } else {
                    stringResource(Res.string.momo_number_hint)
                },
                style = MLinkTypography.BodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        MLGreenButton(
            text = if (loading) stringResource(Res.string.adding) else stringResource(Res.string.add_account),
            onClick = onSubmit,
            enabled = !loading && accountNumber.length >= 10
        )

        Spacer(modifier = Modifier.height(MLinkSpacing.Large))
    }
}

private data class SelectableProvider(val provider: Provider) : SelectableItem {
    override val id: String get() = provider.id.toString()

    @Composable
    override fun displayName(): String = provider.name
}

private data class SelectableAccountType(
    override val id: String,
    val name: StringResource,
    val type: AccountTypeSelection
) : SelectableItem {
    @Composable
    override fun displayName(): String = stringResource(name)
}
