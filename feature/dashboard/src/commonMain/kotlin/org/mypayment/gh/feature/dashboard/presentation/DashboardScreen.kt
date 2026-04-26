package org.mypayment.gh.feature.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLCard
import com.mypayment.gh.core.designsystem.MLCheckbox
import com.mypayment.gh.core.designsystem.MLGreenButton
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLOutlinedButton
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.ThemePreference
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.mypayment.gh.feature.dashboard.presentation.tabs.CreateRequestTab
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Suppress("unused")
@Composable
fun DashboardScreen(
    state: DashboardState,
    effect: Flow<DashboardEffect>,
    commonEffect: Flow<CommonEffect>,
    action: (DashboardIntent) -> Unit,
    onNavigateToAddAccount: () -> Unit,
    onNavigateToShare: (String, String, Boolean, String, Long, String, String) -> Unit,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        effect.collect { eff ->
            when (eff) {
                is DashboardEffect.NavigateToShare -> {
                    onNavigateToShare(
                        eff.request.id,
                        eff.request.amount.orEmpty(),
                        eff.request.allowPayerAmount,
                        eff.request.description.orEmpty(),
                        eff.request.account.id,
                        eff.request.paymentLink,
                        eff.request.token
                    )
                }
                DashboardEffect.NavigateToAddAccount -> onNavigateToAddAccount()
                DashboardEffect.NavigateToLogin -> onLogout()
                is DashboardEffect.ShowSuccess -> {}
            }
        }
    }

    Scaffold(
        topBar = {},
        bottomBar = {
            DashboardBottomBar(
                selectedTab = state.selectedTab,
                onTabSelected = { action(DashboardIntent.SelectTab(it)) }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (state.selectedTab) {
                0 -> CreateRequestTab(
                    onNavigateToAddAccount = onNavigateToAddAccount,
                    onNavigateToShare = onNavigateToShare,
                    pendingRequestAccountId = state.pendingRequestAccountId,
                    onPendingAccountConsumed = { action(DashboardIntent.ClearPendingAccount) },
                    modifier = modifier
                )
                1 -> HistoryTab(state, action)
                2 -> AccountsTab(state, action)
                3 -> ProfileTab(state, action)
            }

            if (state.editingAccount != null) {
                AccountEditSheet(state = state, action = action)
            }
        }
    }
}

@Composable
private fun DashboardBottomBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MLinkSpacing.Small),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomNavItem(MLinkIcons.Send(), "Request", selectedTab == 0) { onTabSelected(0) }
            BottomNavItem(MLinkIcons.History(), "History", selectedTab == 1) { onTabSelected(1) }
            BottomNavItem(MLinkIcons.CreditCard(), "Accounts", selectedTab == 2) { onTabSelected(2) }
            BottomNavItem(MLinkIcons.User(), "Profile", selectedTab == 3) { onTabSelected(3) }
        }
    }
}

@Composable
private fun BottomNavItem(icon: Painter, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(MLinkSpacing.Small),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = icon,
            contentDescription = label,
            tint = if (selected) MLinkColors.Green500 else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MLinkTypography.Caption,
            color = if (selected) MLinkColors.Green500 else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ── History Tab ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryTab(state: DashboardState, action: (DashboardIntent) -> Unit) {
    val pullState = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = state.isRefreshingHistory,
        onRefresh = { action(DashboardIntent.LoadTransactions(refresh = true)) },
        modifier = Modifier.fillMaxSize(),
        state = pullState,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = state.isRefreshingHistory,
                modifier = Modifier.align(Alignment.TopCenter),
                color = MLinkColors.Green500,
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    ) {
        if (state.transactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyStateMessage(
                    icon = MLinkIcons.History(),
                    title = "No transactions yet",
                    subtitle = "Your payment requests will appear here"
                )
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(state.transactions) { index, transaction ->
                        TransactionRow(transaction)
                        if (index < state.transactions.lastIndex) {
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
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val (iconBg, iconTint) = when (transaction.status) {
        TransactionStatus.PAID -> Pair(MLinkColors.Green500, MLinkColors.White)
        TransactionStatus.PENDING -> Pair(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
        TransactionStatus.CANCELLED -> Pair(MLinkColors.Red500, MLinkColors.White)
        TransactionStatus.EXPIRED -> Pair(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }
    val statusIcon = when (transaction.status) {
        TransactionStatus.PAID -> MLinkIcons.CheckCircle()
        TransactionStatus.PENDING -> MLinkIcons.Clock()
        TransactionStatus.CANCELLED, TransactionStatus.EXPIRED -> MLinkIcons.Close()
    }
    val amountColor = when (transaction.status) {
        TransactionStatus.PAID -> MLinkColors.Green500
        TransactionStatus.PENDING -> MLinkColors.Orange500
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusLabel = when (transaction.status) {
        TransactionStatus.PAID -> "Completed"
        TransactionStatus.PENDING -> "Pending"
        TransactionStatus.CANCELLED -> "Cancelled"
        TransactionStatus.EXPIRED -> "Expired"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {}
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.MediumLarge),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(iconBg, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = statusIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.description,
                style = MLinkTypography.BodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${transaction.accountName} • ${formatDate(transaction.date)}",
                style = MLinkTypography.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(MLinkSpacing.Small))

        Column(horizontalAlignment = Alignment.End) {
            if (transaction.allowPayerAmount) {
                Text(
                    text = "Open",
                    style = MLinkTypography.BodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "€${transaction.amount}",
                    style = MLinkTypography.BodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = amountColor
                )
            }
            Text(
                text = statusLabel,
                style = MLinkTypography.Caption,
                color = amountColor
            )
        }

        Spacer(modifier = Modifier.width(MLinkSpacing.Small))
        Icon(
            painter = MLinkIcons.ArrowLeft(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier
                .size(16.dp)
                .rotate(180f)
        )
    }
}

// ── Accounts Tab ──────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountsTab(state: DashboardState, action: (DashboardIntent) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Accounts",
                    style = MLinkTypography.Heading2,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    painter = MLinkIcons.Plus(),
                    contentDescription = "Add account",
                    tint = MLinkColors.Green500,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { action(DashboardIntent.NavigateToAddAccount) }
                        .padding(2.dp)
                )
            }
        }

        val pullState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = state.isRefreshingAccounts,
            onRefresh = { action(DashboardIntent.LoadAccounts(refresh = true)) },
            modifier = Modifier.fillMaxSize(),
            state = pullState,
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = state.isRefreshingAccounts,
                    modifier = Modifier.align(Alignment.TopCenter),
                    color = MLinkColors.Green500,
                    containerColor = MaterialTheme.colorScheme.surface
                )
            }
        ) {
            if (state.accounts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyStateMessage(
                        icon = MLinkIcons.CreditCard(),
                        title = "No accounts yet",
                        subtitle = "Add a bank or mobile money account to get started"
                    )
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        itemsIndexed(state.accounts) { index, account ->
                            AccountRow(
                                account = account,
                                onClick = { action(DashboardIntent.ShowAccountSheet(account)) }
                            )
                            if (index < state.accounts.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    thickness = 0.5.dp,
                                    modifier = Modifier.padding(start = 76.dp)
                                )
                            }
                        }
                        item {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { action(DashboardIntent.NavigateToAddAccount) }
                                    .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.MediumLarge),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(MLinkColors.Green50, shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = MLinkIcons.Plus(),
                                        contentDescription = null,
                                        tint = MLinkColors.Green500,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
                                Text(
                                    text = "Add Account",
                                    style = MLinkTypography.Body,
                                    fontWeight = FontWeight.Medium,
                                    color = MLinkColors.Green500
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountRow(
    account: org.mypayment.gh.feature.account.domain.model.Account,
    onClick: () -> Unit
) {
    val isMobileMoney = account.type == org.mypayment.gh.feature.account.domain.model.AccountType.MOBILE_MONEY
    val initials = accountInitials(account.providerName)
    val avatarBg = if (isMobileMoney) MLinkColors.Yellow100 else MLinkColors.Blue50
    val avatarText = if (isMobileMoney) MLinkColors.Yellow800 else MLinkColors.Blue800

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar with initials
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(avatarBg),
            contentAlignment = Alignment.Center
        ) {
            Text(text = initials, style = MLinkTypography.BodyMedium, fontWeight = FontWeight.Bold, color = avatarText)
        }

        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))

        Column(modifier = Modifier.weight(1f)) {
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
                text = if (isMobileMoney) "Mobile Money" else "Bank",
                style = MLinkTypography.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (account.isDefault) {
            Box(
                modifier = Modifier
                    .background(MLinkColors.Green50, shape = MLinkShapes.Small)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(text = "Default", style = MLinkTypography.Caption, color = MLinkColors.Green600)
            }
            Spacer(modifier = Modifier.width(MLinkSpacing.Small))
        }

        Icon(
            painter = MLinkIcons.ArrowLeft(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier
                .size(16.dp)
                .rotate(180f)
        )
    }
}

// ── Account Edit Sheet ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountEditSheet(state: DashboardState, action: (DashboardIntent) -> Unit) {
    val account = state.editingAccount ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { action(DashboardIntent.HideAccountSheet) },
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
            Text(text = account.displayName, style = MLinkTypography.Heading3, color = MaterialTheme.colorScheme.onSurface)
            Text(text = "•••• ${account.number}", style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurfaceVariant)

            MLHorizontalDivider()

            MLTextField(
                value = state.editLabel,
                onValueChange = { action(DashboardIntent.UpdateEditLabel(it)) },
                placeholder = "Account label (optional)"
            )

            MLCheckbox(
                checked = state.editIsDefault,
                onCheckedChange = { action(DashboardIntent.ToggleEditDefault(it)) },
                label = "Set as default account"
            )

            if (state.updateError != null) {
                Text(text = state.updateError, style = MLinkTypography.Body, color = MLinkColors.Red600)
            }

            MLHorizontalDivider()

            if (state.isUpdatingAccount) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MLinkColors.Green500)
                }
            } else {
                MLGreenButton(
                    text = "Save Changes",
                    onClick = { action(DashboardIntent.SaveAccountChanges) },
                    modifier = Modifier.fillMaxWidth()
                )
                MLOutlinedButton(
                    text = "Request Payment",
                    onClick = {
                        action(DashboardIntent.HideAccountSheet)
                        action(DashboardIntent.RequestPaymentForAccount(account.id))
                        action(DashboardIntent.SelectTab(0))
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ── Profile Tab ───────────────────────────────────────────────────────────────

@Composable
private fun ProfileTab(state: DashboardState, action: (DashboardIntent) -> Unit) {
    val fullName = listOfNotNull(state.userFirstName, state.userLastName)
        .joinToString(" ").ifBlank { "My Account" }
    val initials = listOfNotNull(
        state.userFirstName?.firstOrNull(),
        state.userLastName?.firstOrNull()
    ).joinToString("").uppercase().ifBlank { "?" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.XLarge),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(MLinkColors.Green100, shape = MLinkShapes.Circle)
                        .border(2.dp, MLinkColors.Green200, shape = MLinkShapes.Circle),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = initials, style = MLinkTypography.Heading2, color = MLinkColors.Green700)
                }
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
                Text(text = fullName, style = MLinkTypography.Heading3, color = MaterialTheme.colorScheme.onSurface)
                if (!state.userPhone.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = state.userPhone, style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

        // Info rows
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MLinkSpacing.Medium),
            shape = MLinkShapes.Medium,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Column {
                ProfileRow(label = "Full name", value = fullName)
                if (!state.userPhone.isNullOrBlank()) {
                    MLHorizontalDivider()
                    ProfileRow(label = "Phone", value = state.userPhone)
                }
            }
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

        // Theme selector
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MLinkSpacing.Medium),
            shape = MLinkShapes.Medium,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Column {
                Text(
                    text = "Appearance",
                    style = MLinkTypography.BodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Small)
                )
                MLHorizontalDivider()
                ThemeOption(
                    label = "Light",
                    selected = state.themePreference == ThemePreference.LIGHT,
                    onClick = { action(DashboardIntent.SetTheme(ThemePreference.LIGHT)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                ThemeOption(
                    label = "Dark",
                    selected = state.themePreference == ThemePreference.DARK,
                    onClick = { action(DashboardIntent.SetTheme(ThemePreference.DARK)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                ThemeOption(
                    label = "System default",
                    selected = state.themePreference == ThemePreference.SYSTEM,
                    onClick = { action(DashboardIntent.SetTheme(ThemePreference.SYSTEM)) }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Sign out
        Box(modifier = Modifier.fillMaxWidth().padding(MLinkSpacing.Medium)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MLinkShapes.Medium,
                color = MLinkColors.Red100,
                onClick = { action(DashboardIntent.Logout) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MLinkSpacing.Medium),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = MLinkIcons.ArrowLeft(),
                        contentDescription = null,
                        tint = MLinkColors.Red600,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                    Text(text = "Sign Out", style = MLinkTypography.BodyLarge, color = MLinkColors.Red600)
                }
            }
        }
        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
    }
}

@Composable
private fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurface)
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

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurface)
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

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
        Text(text = subtitle, style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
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

@OptIn(ExperimentalTime::class)
fun formatDate(timestamp: Long): String {
    val instant = Instant.fromEpochMilliseconds(timestamp)
    val timeZone = TimeZone.currentSystemDefault()
    val date = instant.toLocalDateTime(timeZone).date
    val today = Clock.System.now().toLocalDateTime(timeZone).date
    val yesterday = today.minus(1, DateTimeUnit.DAY)
    return when (date) {
        today -> "Today"
        yesterday -> "Yesterday"
        else -> "${date.day.toString().padStart(2, '0')}/${date.month.number.toString().padStart(2, '0')}/${date.year}"
    }
}

