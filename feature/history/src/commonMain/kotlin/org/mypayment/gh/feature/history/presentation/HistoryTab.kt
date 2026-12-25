package org.mypayment.gh.feature.history.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialogHost
import com.mypayment.gh.core.designsystem.FlagBadge
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.shimmerBrush
import com.mypayment.gh.core.designsystem.util.currencySymbol
import com.mypayment.gh.core.mvi.toUserMessage
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.mypayment.gh.feature.history.domain.model.Transaction
import org.mypayment.gh.feature.history.domain.model.TransactionStatus
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.any_amount
import paymentapp.core.designsystem.generated.resources.clear
import paymentapp.core.designsystem.generated.resources.date_format
import paymentapp.core.designsystem.generated.resources.months_short
import paymentapp.core.designsystem.generated.resources.no_results_for
import paymentapp.core.designsystem.generated.resources.no_transactions_subtitle
import paymentapp.core.designsystem.generated.resources.no_transactions_title
import paymentapp.core.designsystem.generated.resources.search_hint
import paymentapp.core.designsystem.generated.resources.status_cancelled
import paymentapp.core.designsystem.generated.resources.status_completed
import paymentapp.core.designsystem.generated.resources.status_expired
import paymentapp.core.designsystem.generated.resources.status_pending
import paymentapp.core.designsystem.generated.resources.today
import paymentapp.core.designsystem.generated.resources.try_different_search
import paymentapp.core.designsystem.generated.resources.yesterday
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private sealed class HistoryListItem {
    data class DateHeader(val key: String, val timestamp: Long) : HistoryListItem()
    data class TxRow(val transaction: Transaction) : HistoryListItem()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryTab(modifier: Modifier = Modifier) {
    val viewModel: HistoryViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    val pullState = rememberPullToRefreshState()

    var searchQuery by remember { mutableStateOf("") }

    // Reload each time the tab is opened, so that new requests and status changes show up.
    // The list already on screen stays there while this runs.
    LaunchedEffect(Unit) { viewModel.sendIntent(HistoryIntent.Load()) }

    val filteredTransactions = remember(state.transactions, searchQuery) {
        if (searchQuery.isBlank()) {
            state.transactions
        } else {
            state.transactions.filter { tx ->
            tx.description.contains(searchQuery, ignoreCase = true) ||
                    tx.accountName.contains(searchQuery, ignoreCase = true)
        }
        }
    }

    val groupedItems = remember(filteredTransactions) {
        buildList {
            var lastKey = ""
            for (tx in filteredTransactions) {
                val key = dateKey(tx.date)
                if (key != lastKey) {
                    add(HistoryListItem.DateHeader(key, tx.date))
                    lastKey = key
                }
                add(HistoryListItem.TxRow(tx))
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { viewModel.sendIntent(HistoryIntent.Load(refresh = true)) },
        modifier = modifier.fillMaxSize(),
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
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ── Search bar ──────────────────────────────────────
                if (state.transactions.isNotEmpty()) {
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Small)
                    )
                }

                when {
                    state.isLoading -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = MLinkSpacing.Medium)
                        ) {
                            repeat(7) { TransactionRowSkeleton() }
                        }
                    }

                    filteredTransactions.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box {
                                    Icon(
                                        painter = MLinkIcons.History(),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.size(64.dp)
                                    )
                                    FlagBadge(
                                        countryCode = state.countryCode,
                                        size = 28.dp,
                                        modifier = Modifier.align(Alignment.BottomEnd)
                                    )
                                }
                                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
                                Text(
                                    text = if (searchQuery.isBlank()) {
                                        stringResource(Res.string.no_transactions_title)
                                    } else {
                                        stringResource(Res.string.no_results_for, searchQuery)
                                    },
                                    style = MLinkTypography.BodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                                Text(
                                    text = if (searchQuery.isBlank()) {
                                        stringResource(Res.string.no_transactions_subtitle)
                                    } else {
                                        stringResource(Res.string.try_different_search)
                                    },
                                    style = MLinkTypography.Body,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    else -> {
                        val listState = rememberLazyListState()
                        val reachedBottom by remember {
                            derivedStateOf {
                                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()
                                last != null && last.index >= listState.layoutInfo.totalItemsCount - 2
                            }
                        }
                        LaunchedEffect(reachedBottom) {
                            if (reachedBottom) viewModel.sendIntent(HistoryIntent.LoadMore)
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState
                        ) {
                            items(groupedItems, key = { item ->
                                when (item) {
                                    is HistoryListItem.DateHeader -> "header:${item.key}"
                                    is HistoryListItem.TxRow -> "tx:${item.transaction.id}"
                                }
                            }) { item ->
                                when (item) {
                                    is HistoryListItem.DateHeader -> DateHeader(formatDateHeader(item.timestamp))
                                    is HistoryListItem.TxRow -> TransactionRow(item.transaction)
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

    ErrorDialogHost(events = viewModel.commonEffect) { it.toUserMessage() }
}

@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900
    val bgColor = if (isDark) MLinkColors.Dark700 else MLinkColors.Gray100

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = MLinkSpacing.Medium, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = MLinkIcons.Search(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(MLinkSpacing.Small))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            textStyle = MLinkTypography.Body.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MLinkColors.Green500),
            singleLine = true,
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.search_hint),
                        style = MLinkTypography.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                inner()
            }
        )
        if (query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(MLinkSpacing.Small))
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
                    .clickable { onQueryChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = MLinkIcons.Close(),
                    contentDescription = stringResource(Res.string.clear),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@Composable
private fun DateHeader(label: String) {
    Text(
        text = label,
        style = MLinkTypography.BodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = MLinkSpacing.Medium,
                end = MLinkSpacing.Medium,
                top = MLinkSpacing.Medium,
                bottom = MLinkSpacing.XSmall
            )
    )
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900
    val isMobileMoney = isMobileMoneyAccount(transaction.accountName)

    val avatarBg = when {
        isMobileMoney && isDark -> MLinkColors.Yellow800.copy(alpha = 0.3f)
        isMobileMoney          -> MLinkColors.Yellow100
        isDark                 -> MLinkColors.Blue800.copy(alpha = 0.3f)
        else                   -> MLinkColors.Blue50
    }
    val avatarIconTint = when {
        isMobileMoney && isDark -> MLinkColors.Yellow100
        isMobileMoney          -> MLinkColors.Yellow800
        isDark                 -> MLinkColors.Blue200
        else                   -> MLinkColors.Blue800
    }

    val amountColor = when (transaction.status) {
        TransactionStatus.PAID -> if (isDark) MLinkColors.Green400 else MLinkColors.Green600
        TransactionStatus.PENDING -> MLinkColors.Orange500
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusLabel = when (transaction.status) {
        TransactionStatus.PAID -> stringResource(Res.string.status_completed)
        TransactionStatus.PENDING -> stringResource(Res.string.status_pending)
        TransactionStatus.CANCELLED -> stringResource(Res.string.status_cancelled)
        TransactionStatus.EXPIRED -> stringResource(Res.string.status_expired)
    }

    val amountText = if (transaction.allowPayerAmount) {
        stringResource(Res.string.any_amount)
    } else {
        "${currencySymbol(transaction.currency)}${transaction.amount}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {}
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Small + 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Avatar with status badge ───────────────────────
        Box(modifier = Modifier.size(52.dp)) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = if (isMobileMoney) MLinkIcons.Mobile() else MLinkIcons.CreditCard(),
                    contentDescription = null,
                    tint = avatarIconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            // Covers the icon, which stays visible if the flag cannot be loaded.
            flagCodeOfCurrency(transaction.currency)?.let { flag ->
                FlagBadge(countryCode = flag, size = 52.dp)
            }
            StatusBadge(
                status = transaction.status,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }

        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))

        // ── Description + account ─────────────────────────
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.description,
                style = MLinkTypography.Body,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = transaction.accountName,
                style = MLinkTypography.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(MLinkSpacing.Small))

        // ── Amount + status ───────────────────────────────
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = amountText,
                style = MLinkTypography.Body,
                fontWeight = FontWeight.SemiBold,
                color = amountColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = statusLabel,
                style = MLinkTypography.Caption,
                color = amountColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun StatusBadge(status: TransactionStatus, modifier: Modifier = Modifier) {
    val (bg, icon) = when (status) {
        TransactionStatus.PAID -> MLinkColors.Green500 to MLinkIcons.Check()
        TransactionStatus.PENDING -> MLinkColors.Orange500 to MLinkIcons.Clock()
        TransactionStatus.CANCELLED -> MLinkColors.Red500 to MLinkIcons.ArrowDown()
        TransactionStatus.EXPIRED -> MLinkColors.Gray400 to MLinkIcons.Clock()
    }
    Box(
        modifier = modifier
            .size(18.dp)
            .clip(CircleShape)
            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = MLinkColors.White,
            modifier = Modifier.size(10.dp)
        )
    }
}

@Composable
private fun TransactionRowSkeleton() {
    val shimmer = shimmerBrush()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Small + 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(shimmer))
        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.58f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmer)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.40f)
                    .height(11.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmer)
            )
        }
        Spacer(modifier = Modifier.width(MLinkSpacing.Small))
        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmer)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(11.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(shimmer)
            )
        }
    }
}

private fun isMobileMoneyAccount(accountName: String) =
    accountName.contains("Money", ignoreCase = true) ||
    accountName.contains("Mobile", ignoreCase = true) ||
    accountName.contains("MoMo", ignoreCase = true)

@OptIn(ExperimentalTime::class)
private fun dateKey(timestamp: Long): String {
    val instant = Instant.fromEpochMilliseconds(timestamp)
    val tz = TimeZone.currentSystemDefault()
    val date = instant.toLocalDateTime(tz).date
    return "${date.year}-${date.month.number}-${date.day}"
}

@OptIn(ExperimentalTime::class)
@Composable
private fun formatDateHeader(timestamp: Long): String {
    val instant = Instant.fromEpochMilliseconds(timestamp)
    val tz = TimeZone.currentSystemDefault()
    val date = instant.toLocalDateTime(tz).date
    val today = Clock.System.now().toLocalDateTime(tz).date
    val yesterday = today.minus(1, DateTimeUnit.DAY)
    return when (date) {
        today -> stringResource(Res.string.today)
        yesterday -> stringResource(Res.string.yesterday)
        else -> stringResource(
            Res.string.date_format,
            stringArrayResource(Res.array.months_short)[date.month.number - 1],
            date.day.toString(),
            date.year.toString()
        )
    }
}
