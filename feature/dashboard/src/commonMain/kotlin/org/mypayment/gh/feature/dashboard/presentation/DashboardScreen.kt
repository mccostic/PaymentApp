package org.mypayment.gh.feature.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLCard
import com.mypayment.gh.core.designsystem.MLCheckbox
import com.mypayment.gh.core.designsystem.MLGreenButton
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLIconCircle
import com.mypayment.gh.core.designsystem.MLOutlinedButton
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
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
                        eff.request.token)
                }
                DashboardEffect.NavigateToAddAccount -> onNavigateToAddAccount()
                DashboardEffect.NavigateToLogin -> onLogout()
                is DashboardEffect.ShowSuccess -> { /* show snack */ }
            }
        }
    }

    Scaffold(
        topBar = {
        },
        bottomBar = {
            DashboardBottomBar(
                selectedTab = state.selectedTab,
                onTabSelected = { action(DashboardIntent.SelectTab(it)) }
            )
        }
    ) { padding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .background(MLinkColors.Gray50)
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

@Suppress("unused")
@Composable
private fun DashboardTopBar() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MLinkColors.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MoneyLink",
                style = MLinkTypography.Heading2,
                color = MLinkColors.Gray900
            )
        }
    }
}

@Composable
private fun DashboardBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MLinkColors.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MLinkSpacing.Small),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomNavItem(
                icon = MLinkIcons.Send(),
                label = "Request",
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )
            BottomNavItem(
                icon = MLinkIcons.History(),
                label = "History",
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
            BottomNavItem(
                icon = MLinkIcons.CreditCard(),
                label = "Accounts",
                selected = selectedTab == 2,
                onClick = { onTabSelected(2) }
            )
            BottomNavItem(
                icon = MLinkIcons.User(),
                label = "Profile",
                selected = selectedTab == 3,
                onClick = { onTabSelected(3) }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: Painter,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(MLinkSpacing.Small),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = icon,
            contentDescription = label,
            tint = if (selected) MLinkColors.Green500 else MLinkColors.Gray400,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MLinkTypography.Caption,
            color = if (selected) MLinkColors.Green500 else MLinkColors.Gray400
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Suppress("unused")
@Composable
private fun HistoryTab(
    state: DashboardState,
    action: (DashboardIntent) -> Unit
) {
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
                containerColor = MLinkColors.White
            )
        }
    ) {
        if (state.transactions.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = MLinkIcons.History(),
                    title = "No transactions yet",
                    subtitle = "Your payment requests will appear here"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(MLinkSpacing.Medium)
            ) {
                items(state.transactions) { transaction ->
                    TransactionItem(transaction)
                    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                }
            }
        }
    }
}

@Composable
private fun TransactionItem(transaction: Transaction) {
    MLCard(
        onClick = { /* Navigate to transaction details */ }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (transaction.allowPayerAmount) {
                        Text(
                            text = "Open amount",
                            style = MLinkTypography.BodyLarge,
                            color = MLinkColors.Gray500
                        )
                    } else {
                        Text(
                            text = "€${transaction.amount}",
                            style = MLinkTypography.BodyLarge,
                            color = MLinkColors.Gray900
                        )
                    }
                    Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                    TransactionStatusBadge(transaction.status)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = transaction.description,
                    style = MLinkTypography.Body,
                    color = MLinkColors.Gray600
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${transaction.accountName} • ${formatDate(transaction.date)}",
                    style = MLinkTypography.Caption,
                    color = MLinkColors.Gray500
                )
            }
        }
    }
}

@Composable
private fun TransactionStatusBadge(status: TransactionStatus) {
    val (bgColor, textColor, icon, text) = when (status) {
        TransactionStatus.PAID -> Tuple4(
            MLinkColors.Green100,
            MLinkColors.Green800,
            MLinkIcons.CheckCircle(),
            "Paid"
        )
        TransactionStatus.PENDING -> Tuple4(
            MLinkColors.Yellow100,
            MLinkColors.Yellow800,
            MLinkIcons.Check(),
            "Pending"
        )
        TransactionStatus.CANCELLED -> Tuple4(
            MLinkColors.Red100,
            MLinkColors.Red800,
            MLinkIcons.Close(),
            "Cancelled"
        )
        TransactionStatus.EXPIRED -> Tuple4(
            MLinkColors.Gray100,
            MLinkColors.Gray600,
            MLinkIcons.Close(),
            "Expired"
        )
    }

    Row(
        modifier = Modifier
            .background(color = bgColor, shape = MLinkShapes.Small)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MLinkTypography.Caption,
            color = textColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("unused")
@Composable
private fun AccountsTab(
    state: DashboardState,
    action: (DashboardIntent) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MLinkColors.White,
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
                    color = MLinkColors.Gray900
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
                    containerColor = MLinkColors.White
                )
            }
        ) {
            if (state.accounts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyStateCard(
                        icon = MLinkIcons.CreditCard(),
                        title = "No accounts yet",
                        subtitle = "Add a bank or mobile money account to get started"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(MLinkSpacing.Medium),
                    verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Small)
                ) {
                    items(state.accounts) { account ->
                        AccountItem(account, action)
                    }
                    item {
                        Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                        MLCard(
                            onClick = { action(DashboardIntent.NavigateToAddAccount) },
                            backgroundColor = MLinkColors.Green50,
                            borderColor = MLinkColors.Green200
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = MLinkIcons.Plus(),
                                    contentDescription = null,
                                    tint = MLinkColors.Green600,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                                Text(
                                    text = "Add Account",
                                    style = MLinkTypography.BodyLarge,
                                    color = MLinkColors.Green600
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
private fun AccountItem(
    account: org.mypayment.gh.feature.account.domain.model.Account,
    action: (DashboardIntent) -> Unit
) {
    MLCard(onClick = { action(DashboardIntent.ShowAccountSheet(account)) }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon circle
            val isMobileMoney = account.type == org.mypayment.gh.feature.account.domain.model.AccountType.MOBILE_MONEY
            MLIconCircle(
                size = 44.dp,
                backgroundColor = if (isMobileMoney) MLinkColors.Yellow100 else MLinkColors.Blue50
            ) {
                Icon(
                    painter = if (isMobileMoney) MLinkIcons.Mobile() else MLinkIcons.CreditCard(),
                    contentDescription = null,
                    tint = if (isMobileMoney) MLinkColors.Yellow800 else MLinkColors.Blue600,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.providerName,
                    style = MLinkTypography.BodyLarge,
                    color = MLinkColors.Gray900
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "•••• ${account.number}",
                    style = MLinkTypography.Body,
                    color = MLinkColors.Gray500
                )
            }
            // Type badge
            Box(
                modifier = Modifier
                    .background(
                        color = if (isMobileMoney) MLinkColors.Yellow100 else MLinkColors.Blue50,
                        shape = MLinkShapes.Small
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isMobileMoney) "Mobile Money" else "Bank",
                    style = MLinkTypography.Caption,
                    color = if (isMobileMoney) MLinkColors.Yellow800 else MLinkColors.Blue800
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountEditSheet(
    state: DashboardState,
    action: (DashboardIntent) -> Unit
) {
    val account = state.editingAccount ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { action(DashboardIntent.HideAccountSheet) },
        sheetState = sheetState,
        containerColor = MLinkColors.White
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
                color = MLinkColors.Gray900
            )
            Text(
                text = "•••• ${account.number}",
                style = MLinkTypography.Body,
                color = MLinkColors.Gray500
            )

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
                Text(
                    text = state.updateError,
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

@Composable
private fun ProfileTab(state: DashboardState, action: (DashboardIntent) -> Unit) {
    val fullName = listOfNotNull(state.userFirstName, state.userLastName)
        .joinToString(" ")
        .ifBlank { "My Account" }
    val initials = listOfNotNull(state.userFirstName?.firstOrNull(), state.userLastName?.firstOrNull())
        .joinToString("").uppercase().ifBlank { "?" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MLinkColors.Gray50)
    ) {
        // Header card with avatar + name
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MLinkColors.White,
            shadowElevation = 1.dp
        ) {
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
                    Text(
                        text = initials,
                        style = MLinkTypography.Heading2,
                        color = MLinkColors.Green700
                    )
                }
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
                Text(
                    text = fullName,
                    style = MLinkTypography.Heading3,
                    color = MLinkColors.Gray900
                )
                if (!state.userPhone.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.userPhone,
                        style = MLinkTypography.Body,
                        color = MLinkColors.Gray500
                    )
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
            color = MLinkColors.White,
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

        Spacer(modifier = Modifier.weight(1f))

        // Logout button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Medium)
        ) {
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
                    Text(
                        text = "Sign Out",
                        style = MLinkTypography.BodyLarge,
                        color = MLinkColors.Red600
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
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
        Text(text = label, style = MLinkTypography.Body, color = MLinkColors.Gray500)
        Text(text = value, style = MLinkTypography.Body, color = MLinkColors.Gray900)
    }
}

// ============================================================================
// Helper Components
// ============================================================================
@Composable
private fun InfoBanner(
    message: String,
    icon: Painter
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MLinkSpacing.Medium)
            .background(
                color = MLinkColors.Blue50,
                shape = MLinkShapes.Medium
            )
            .border(
                width = 1.dp,
                color = MLinkColors.Blue200,
                shape = MLinkShapes.Medium
            )
            .padding(MLinkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = MLinkColors.Blue500,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(MLinkSpacing.Small))
        Text(
            text = message,
            style = MLinkTypography.BodySmall,
            color = MLinkColors.Blue800
        )
    }
}

@Composable
private fun EmptyStateCard(
    icon: Painter,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MLinkSpacing.XLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = MLinkColors.Gray300,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
        Text(
            text = title,
            style = MLinkTypography.BodyLarge,
            color = MLinkColors.Gray500
        )
        Spacer(modifier = Modifier.height(MLinkSpacing.Small))
        Text(
            text = subtitle,
            style = MLinkTypography.Body,
            color = MLinkColors.Gray400
        )
    }
}

@OptIn(ExperimentalTime::class)
fun formatDate(timestamp: Long): String {
    val instant = Instant.fromEpochMilliseconds(timestamp)
    val timeZone = TimeZone.currentSystemDefault()

    val date = instant.toLocalDateTime(timeZone).date
    val today = Clock.System.now().toLocalDateTime(timeZone).date

    // Calculate yesterday by subtracting 1 day from today
    val yesterday = today.minus(1, DateTimeUnit.DAY)

    return when (date) {
        today -> "Today"
        yesterday -> "Yesterday"
        else -> {
            "${date.day.toString().padStart(2, '0')}/" +
                    "${date.month.number.toString().padStart(2, '0')}/" +
                    "${date.year}"
        }
    }
}

// Helper tuple class
private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
