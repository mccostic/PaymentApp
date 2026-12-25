package org.mypayment.gh.feature.account.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialogHost
import com.mypayment.gh.core.designsystem.FlagBadge
import com.mypayment.gh.core.designsystem.MLCheckbox
import com.mypayment.gh.core.designsystem.MLConfirmDialog
import com.mypayment.gh.core.designsystem.MLGreenButton
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLSwipeActionBox
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.asString
import com.mypayment.gh.core.designsystem.shimmerBrush
import com.mypayment.gh.core.mvi.toUserMessage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.account_label_optional
import paymentapp.core.designsystem.generated.resources.add_account
import paymentapp.core.designsystem.generated.resources.bank
import paymentapp.core.designsystem.generated.resources.deactivate
import paymentapp.core.designsystem.generated.resources.deactivate_account_message
import paymentapp.core.designsystem.generated.resources.deactivate_account_title
import paymentapp.core.designsystem.generated.resources.default_badge
import paymentapp.core.designsystem.generated.resources.inactive
import paymentapp.core.designsystem.generated.resources.mobile_money
import paymentapp.core.designsystem.generated.resources.no_accounts_subtitle
import paymentapp.core.designsystem.generated.resources.no_accounts_title
import paymentapp.core.designsystem.generated.resources.reactivate
import paymentapp.core.designsystem.generated.resources.reactivate_account_message
import paymentapp.core.designsystem.generated.resources.reactivate_account_title
import paymentapp.core.designsystem.generated.resources.request_payment
import paymentapp.core.designsystem.generated.resources.save_changes
import paymentapp.core.designsystem.generated.resources.set_as_default

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsTab(
    onNavigateToAddAccount: () -> Unit,
    onRequestPaymentForAccount: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: AccountsViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AccountsEffect.NavigateToAddAccount -> onNavigateToAddAccount()
                is AccountsEffect.RequestPaymentForAccount ->
                    onRequestPaymentForAccount(effect.accountId)
            }
        }
    }

    val pullState = rememberPullToRefreshState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.sendIntent(AccountsIntent.NavigateToAddAccount) },
                containerColor = MLinkColors.Green500,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    painter = MLinkIcons.Plus(),
                    contentDescription = stringResource(Res.string.add_account)
                )
            }
        }
    ) { _ ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.sendIntent(AccountsIntent.LoadAccounts(refresh = true)) },
            modifier = Modifier.fillMaxSize(),
            state = pullState,
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = state.isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter),
                    color = MLinkColors.Green500,
                    containerColor = MaterialTheme.colorScheme.surface
                )
            }
        ) {
            when {
                state.isLoading -> {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            repeat(5) { index ->
                                AccountRowSkeleton()
                                if (index < 4) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        thickness = 0.5.dp,
                                        modifier = Modifier.padding(start = 76.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                state.accounts.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateMessage(
                            icon = MLinkIcons.CreditCard(),
                            title = stringResource(Res.string.no_accounts_title),
                            subtitle = stringResource(Res.string.no_accounts_subtitle)
                        )
                    }
                }
                else -> {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        val listState = rememberLazyListState()
                        val reachedBottom by remember {
                            derivedStateOf {
                                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()
                                last != null && last.index >= listState.layoutInfo.totalItemsCount - 2
                            }
                        }
                        LaunchedEffect(reachedBottom) {
                            if (reachedBottom) viewModel.sendIntent(AccountsIntent.LoadMore)
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            contentPadding = PaddingValues(top = MLinkSpacing.Medium)
                        ) {
                            itemsIndexed(state.accounts, key = { _, account -> account.id }) { index, account ->
                                MLSwipeActionBox(
                                    actionLabel = stringResource(Res.string.deactivate),
                                    enabled = account.isActive && state.busyAccountId == null,
                                    onAction = {
                                        viewModel.sendIntent(AccountsIntent.AskToDeactivate(account))
                                    }
                                ) {
                                    AccountRow(
                                        account = account,
                                        isBusy = state.busyAccountId == account.id,
                                        onClick = {
                                            viewModel.sendIntent(AccountsIntent.ShowAccountSheet(account))
                                        }
                                    )
                                }
                                if (index < state.accounts.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        thickness = 0.5.dp,
                                        modifier = Modifier.padding(start = 76.dp)
                                    )
                                }
                            }
                            if (state.isLoadingMore) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(MLinkSpacing.Medium),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = MLinkColors.Green500,
                                            strokeWidth = 2.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.editingAccount != null) {
        AccountEditSheet(state = state, action = viewModel::sendIntent)
    }

    state.accountToDeactivate?.let { account ->
        MLConfirmDialog(
            title = stringResource(Res.string.deactivate_account_title),
            message = stringResource(
                Res.string.deactivate_account_message,
                account.accountLabel ?: account.providerName,
                account.number
            ),
            confirmText = stringResource(Res.string.deactivate),
            onConfirm = { viewModel.sendIntent(AccountsIntent.ConfirmDeactivate) },
            onDismiss = { viewModel.sendIntent(AccountsIntent.CancelDeactivate) }
        )
    }

    state.accountToReactivate?.let { account ->
        MLConfirmDialog(
            title = stringResource(Res.string.reactivate_account_title),
            message = stringResource(
                Res.string.reactivate_account_message,
                account.accountLabel ?: account.providerName,
                account.number
            ),
            confirmText = stringResource(Res.string.reactivate),
            isDestructive = false,
            onConfirm = { viewModel.sendIntent(AccountsIntent.ConfirmReactivate) },
            onDismiss = { viewModel.sendIntent(AccountsIntent.CancelReactivate) }
        )
    }

    ErrorDialogHost(events = viewModel.commonEffect) { it.toUserMessage() }
}

@Composable
private fun AccountRowSkeleton() {
    val shimmer = shimmerBrush()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(shimmer)
        )
        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmer)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.50f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmer)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.38f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmer)
            )
        }
        Spacer(modifier = Modifier.width(MLinkSpacing.Small))
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(shimmer)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountEditSheet(state: AccountsState, action: (AccountsIntent) -> Unit) {
    val account = state.editingAccount ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { action(AccountsIntent.HideAccountSheet) },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MLinkSpacing.Medium)
                .padding(bottom = MLinkSpacing.XLarge),
            verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
        ) {
            Text(
                text = account.displayName,
                style = MLinkTypography.Heading3,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "•••• ${account.number}",
                style = MLinkTypography.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MLHorizontalDivider()

            MLTextField(
                value = state.editLabel,
                onValueChange = { action(AccountsIntent.UpdateEditLabel(it)) },
                placeholder = stringResource(Res.string.account_label_optional)
            )

            MLCheckbox(
                checked = state.editIsDefault,
                onCheckedChange = { action(AccountsIntent.ToggleEditDefault(it)) },
                label = stringResource(Res.string.set_as_default)
            )

            if (state.updateError != null) {
                Text(
                    text = state.updateError.asString(),
                    style = MLinkTypography.Body,
                    color = MLinkColors.Red600
                )
            }

            MLHorizontalDivider()

            if (state.isUpdatingAccount) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MLinkColors.Green500)
                }
            } else {
                if (state.hasChanges) {
                    MLGreenButton(
                        text = stringResource(Res.string.save_changes),
                        onClick = { action(AccountsIntent.SaveAccountChanges) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedButton(
                    onClick = {
                        action(AccountsIntent.HideAccountSheet)
                        action(AccountsIntent.RequestPaymentForAccount(account.id))
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MLinkColors.Green500
                    ),
                    border = BorderStroke(2.dp, MLinkColors.Green500),
                    shape = MLinkShapes.Large
                ) {
                    Text(
                        text = stringResource(Res.string.request_payment),
                        style = MLinkTypography.Button,
                        color = MLinkColors.Green500
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountRow(account: Account, isBusy: Boolean, onClick: () -> Unit) {
    val isMobileMoney = account.type == AccountType.MOBILE_MONEY
    val avatarBg = if (isMobileMoney) MLinkColors.Yellow100 else MLinkColors.Blue50
    val avatarText = if (isMobileMoney) MLinkColors.Yellow800 else MLinkColors.Blue800

    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Opaque, so the swipe background only shows where the row has moved away.
            .background(MaterialTheme.colorScheme.surface)
            .clickable(enabled = !isBusy, onClick = onClick)
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val contentAlpha = if (account.isActive) 1f else 0.5f
        Box(modifier = Modifier.size(48.dp).alpha(contentAlpha)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = accountInitials(account.providerName),
                    style = MLinkTypography.BodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = avatarText
                )
            }
            if (account.countryCode.length == 2) {
                FlagBadge(
                    countryCode = account.countryCode,
                    size = 22.dp,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }

        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))

        Column(modifier = Modifier.weight(1f).alpha(contentAlpha)) {
            Text(
                text = account.accountLabel ?: account.providerName,
                style = MLinkTypography.Body,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "•••• ${account.number}",
                style = MLinkTypography.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isMobileMoney) stringResource(Res.string.mobile_money) else stringResource(Res.string.bank),
                style = MLinkTypography.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!account.isActive) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = MLinkShapes.Small)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(Res.string.inactive),
                    style = MLinkTypography.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(MLinkSpacing.Small))
        } else if (account.isDefault) {
            Box(
                modifier = Modifier
                    .background(MLinkColors.Green50, shape = MLinkShapes.Small)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(text = stringResource(Res.string.default_badge), style = MLinkTypography.Caption, color = MLinkColors.Green600)
            }
            Spacer(modifier = Modifier.width(MLinkSpacing.Small))
        }

        if (isBusy) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = MLinkColors.Green500,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                painter = MLinkIcons.ArrowLeft(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp).rotate(180f)
            )
        }
    }
}

@Composable
private fun EmptyStateMessage(icon: Painter, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MLinkSpacing.XLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
        Text(text = title, style = MLinkTypography.BodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(MLinkSpacing.Small))
        Text(
            textAlign = TextAlign.Center,
            text = subtitle,
            style = MLinkTypography.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

private fun accountInitials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "??"
    }
}
