package org.mypayment.gh.feature.dashboard.presentation

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.tab_accounts
import paymentapp.core.designsystem.generated.resources.tab_history
import paymentapp.core.designsystem.generated.resources.tab_profile
import paymentapp.core.designsystem.generated.resources.tab_request
import org.jetbrains.compose.resources.stringResource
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import org.koin.compose.viewmodel.koinViewModel
import org.mypayment.gh.feature.account.presentation.AccountsTab
import org.mypayment.gh.feature.history.presentation.HistoryTab
import org.mypayment.gh.feature.profile.presentation.ProfileTab
import org.mypayment.gh.feature.request.presentation.CreateRequestTab

@Composable
fun DashboardScreen(
    onNavigateToAddAccount: () -> Unit,
    onNavigateToShare: (String, String, Boolean, String, Long, String, String, String) -> Unit,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: DashboardViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {},
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            DashboardBottomBar(
                selectedTab = state.selectedTab,
                onTabSelected = { viewModel.sendIntent(DashboardIntent.SelectTab(it)) }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (state.selectedTab) {
                0 -> CreateRequestTab(
                    onNavigateToAddAccount = onNavigateToAddAccount,
                    onNavigateToShare = onNavigateToShare,
                    onShowMoreAccounts = {
                        viewModel.sendIntent(DashboardIntent.SelectTab(2))
                    },
                    pendingRequestAccountId = state.pendingRequestAccountId,
                    onPendingAccountConsumed = {
                        viewModel.sendIntent(DashboardIntent.ClearPendingAccount)
                    }
                )
                1 -> HistoryTab()
                2 -> AccountsTab(
                    onNavigateToAddAccount = onNavigateToAddAccount,
                    onRequestPaymentForAccount = { accountId ->
                        viewModel.sendIntent(DashboardIntent.SetPendingAccount(accountId))
                        viewModel.sendIntent(DashboardIntent.SelectTab(0))
                    }
                )
                3 -> ProfileTab(onLogout = onLogout)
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
            BottomNavItem(MLinkIcons.Send(), stringResource(Res.string.tab_request), selectedTab == 0) { onTabSelected(0) }
            BottomNavItem(MLinkIcons.History(), stringResource(Res.string.tab_history), selectedTab == 1) { onTabSelected(1) }
            BottomNavItem(MLinkIcons.CreditCard(), stringResource(Res.string.tab_accounts), selectedTab == 2) { onTabSelected(2) }
            BottomNavItem(MLinkIcons.User(), stringResource(Res.string.tab_profile), selectedTab == 3) { onTabSelected(3) }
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
