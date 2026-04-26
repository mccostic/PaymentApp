package org.mypayment.gh.feature.dashboard.presentation

import androidx.compose.foundation.background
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLCheckbox
import com.mypayment.gh.core.designsystem.MLGreenButton
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLOutlinedButton
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow
import org.mypayment.gh.feature.dashboard.presentation.tabs.AccountsTab
import org.mypayment.gh.feature.dashboard.presentation.tabs.CreateRequestTab
import org.mypayment.gh.feature.dashboard.presentation.tabs.HistoryTab
import org.mypayment.gh.feature.dashboard.presentation.tabs.ProfileTab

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
