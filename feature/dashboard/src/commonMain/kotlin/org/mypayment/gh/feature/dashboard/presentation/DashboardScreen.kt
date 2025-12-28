package org.mypayment.gh.feature.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLCard
import com.mypayment.gh.core.designsystem.MLIconButton
import com.mypayment.gh.core.designsystem.MLPrimaryButton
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
    onNavigateToShare: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Handle effects
    LaunchedEffect(Unit) {
        effect.collect { eff ->
            when (eff) {
                is DashboardEffect.NavigateToShare -> onNavigateToShare(eff.requestId)
                DashboardEffect.NavigateToAddAccount -> onNavigateToAddAccount()
                is DashboardEffect.ShowSuccess -> {
                    // Show toast/snackbar
                }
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
                0 -> CreateRequestTab(state, action)
                1 -> HistoryTab(state, action)
                2 -> AccountsTab(state, action)
                3 -> ProfileTab()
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
    icon: androidx.compose.ui.graphics.painter.Painter,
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

@Composable
private fun CreateRequestTab(
    state: DashboardState,
    action: (DashboardIntent) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(MLinkSpacing.Medium)
    ) {
        // Account Selection Section
        item {
            AccountSelectionCard(
                accounts = state.accounts,
                selectedAccount = state.selectedAccount,
                onSelectAccount = { action(DashboardIntent.SelectAccount(it?.id)) },
                onAddAccount = { action(DashboardIntent.NavigateToAddAccount) }
            )
            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
        }

        // Payment Details Section
        if (state.selectedAccount != null) {
            item {
                PaymentDetailsCard(
                    amount = state.amount,
                    description = state.description,
                    allowPayerAmount = state.allowPayerAmount,
                    selectedAccount = state.selectedAccount,
                    loading = state.loading,
                    error = state.error,
                    onAmountChange = { action(DashboardIntent.UpdateAmount(it)) },
                    onDescriptionChange = { action(DashboardIntent.UpdateDescription(it)) },
                    onTogglePayerAmount = { action(DashboardIntent.ToggleAllowPayerAmount(it)) },
                    onCreateRequest = { action(DashboardIntent.CreatePaymentRequest) }
                )
            }
        } else if (state.accounts.isNotEmpty()) {
            item {
                EmptyStateCard(
                    icon = MLinkIcons.ArrowUp(),
                    title = "Select an account above",
                    subtitle = "Choose where you want to receive the money"
                )
            }
        }
    }
}

@Composable
private fun AccountSelectionCard(
    accounts: List<PaymentAccount>,
    selectedAccount: PaymentAccount?,
    onSelectAccount: (PaymentAccount?) -> Unit,
    onAddAccount: () -> Unit
) {
    MLCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Medium),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Choose account to receive money",
                style = MLinkTypography.BodyLarge,
                color = MLinkColors.Gray900
            )
            MLIconButton(
                onClick = onAddAccount,
                backgroundColor = MLinkColors.Green500
            ) {
                Icon(
                    painter = MLinkIcons.Plus(),
                    contentDescription = "Add account",
                    tint = MLinkColors.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (accounts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.Large),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = MLinkIcons.CreditCard(),
                    contentDescription = null,
                    tint = MLinkColors.Gray300,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
                Text(
                    text = "No accounts added yet",
                    style = MLinkTypography.Body,
                    color = MLinkColors.Gray500
                )
                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                MLPrimaryButton(
                    text = "Add Account",
                    onClick = onAddAccount
                )
            }
        } else {
            if (selectedAccount == null) {
                InfoBanner(
                    message = "Select an account to receive payments",
                    icon = MLinkIcons.Info()
                )
            }

            Column(
                modifier = Modifier.padding(
                    start = MLinkSpacing.Medium,
                    end = MLinkSpacing.Medium,
                    bottom = MLinkSpacing.Medium
                )
            ) {
                accounts.forEach { account ->
                    AccountItem(
                        account = account,
                        selected = selectedAccount?.id == account.id,
                        onClick = { onSelectAccount(if (selectedAccount?.id == account.id) null else account) }
                    )
                    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                }
            }
        }
    }
}

@Composable
private fun AccountItem(
    account: PaymentAccount,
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

@Composable
private fun PaymentDetailsCard(
    amount: String,
    description: String,
    allowPayerAmount: Boolean,
    selectedAccount: PaymentAccount,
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
        modifier = Modifier
        .clickable(interactionSource = interactionSource, indication = null) {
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
                androidx.compose.material3.Checkbox(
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

@Suppress("unused")
@Composable
private fun HistoryTab(
    state: DashboardState,
    action: (DashboardIntent) -> Unit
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
                    Text(
                        text = "€${transaction.amount}",
                        style = MLinkTypography.BodyLarge,
                        color = MLinkColors.Gray900
                    )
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

@Suppress("unused")
@Composable
private fun AccountsTab(
    state: DashboardState,
    action: (DashboardIntent) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Accounts Management - Coming Soon")
    }
}

@Composable
private fun ProfileTab() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Profile - Coming Soon")
    }
}

// ============================================================================
// Helper Components
// ============================================================================
@Composable
private fun InfoBanner(
    message: String,
    icon: androidx.compose.ui.graphics.painter.Painter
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
    icon: androidx.compose.ui.graphics.painter.Painter,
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
