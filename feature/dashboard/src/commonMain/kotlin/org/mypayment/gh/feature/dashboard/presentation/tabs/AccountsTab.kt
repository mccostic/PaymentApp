package org.mypayment.gh.feature.dashboard.presentation.tabs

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import org.mypayment.gh.feature.dashboard.presentation.DashboardIntent
import org.mypayment.gh.feature.dashboard.presentation.DashboardState
import org.mypayment.gh.feature.dashboard.presentation.EmptyStateMessage
import org.mypayment.gh.feature.dashboard.presentation.accountInitials

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AccountsTab(state: DashboardState, action: (DashboardIntent) -> Unit) {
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
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                thickness = 0.5.dp
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { action(DashboardIntent.NavigateToAddAccount) }
                                    .padding(
                                        horizontal = MLinkSpacing.Medium,
                                        vertical = MLinkSpacing.MediumLarge
                                    ),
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
private fun AccountRow(account: Account, onClick: () -> Unit) {
    val isMobileMoney = account.type == AccountType.MOBILE_MONEY
    val avatarBg = if (isMobileMoney) MLinkColors.Yellow100 else MLinkColors.Blue50
    val avatarText = if (isMobileMoney) MLinkColors.Yellow800 else MLinkColors.Blue800

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
