package org.mypayment.gh.feature.dashboard.presentation.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import org.mypayment.gh.feature.dashboard.presentation.DashboardIntent
import org.mypayment.gh.feature.dashboard.presentation.DashboardState
import org.mypayment.gh.feature.dashboard.presentation.EmptyStateMessage
import org.mypayment.gh.feature.dashboard.presentation.Transaction
import org.mypayment.gh.feature.dashboard.presentation.TransactionStatus
import org.mypayment.gh.feature.dashboard.presentation.formatDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HistoryTab(state: DashboardState, action: (DashboardIntent) -> Unit) {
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
        TransactionStatus.PENDING -> Pair(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        TransactionStatus.CANCELLED -> Pair(MLinkColors.Red500, MLinkColors.White)
        TransactionStatus.EXPIRED -> Pair(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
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
