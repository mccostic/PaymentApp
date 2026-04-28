package org.mypayment.gh.feature.request.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLCard
import com.mypayment.gh.core.designsystem.MLCheckbox
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLTextField
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.shimmerBrush
import androidx.compose.ui.unit.sp
import com.mypayment.gh.core.designsystem.util.countryFlagEmoji
import com.mypayment.gh.core.designsystem.util.currencySymbol
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType

private const val MAX_VISIBLE_ACCOUNTS = 10

@Composable
fun PaymentDetailsCard(
    accounts: List<Account>,
    selectedAccount: Account?,
    amount: String,
    description: String,
    allowPayerAmount: Boolean,
    isLoadingAccounts: Boolean,
    error: String?,
    onSelectAccount: (Account?) -> Unit,
    onAmountChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTogglePayerAmount: (Boolean) -> Unit,
    onAddAccount: () -> Unit,
    onShowMoreAccounts: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }

    var accountsExpanded by remember { mutableStateOf(selectedAccount == null) }

    LaunchedEffect(selectedAccount) {
        if (selectedAccount != null) accountsExpanded = false
    }

    MLCard(
        modifier = Modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) { focusManager.clearFocus() }
    ) {
        Column(modifier = Modifier.padding(MLinkSpacing.Medium)) {

            // ── Payment request details ───────────────────────────
            Text(
                text = "Payment request details",
                style = MLinkTypography.BodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

            MLTextField(
                value = description,
                onValueChange = onDescriptionChange,
                placeholder = "What's this for?",
                maxLength = 50
            )

            if (!allowPayerAmount) {
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
                MLTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    placeholder = "0.00",
                    keyboardType = KeyboardType.Decimal,
                    leadingIcon = {
                        Text(
                            text = selectedAccount?.currency?.takeIf { it.isNotBlank() }?.let { currencySymbol(it) } ?: "—",
                            style = MLinkTypography.BodyLarge,
                            color = if (selectedAccount?.currency.isNullOrBlank())
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(MLinkSpacing.Small))

            MLCheckbox(
                checked = allowPayerAmount,
                onCheckedChange = onTogglePayerAmount,
                label = "Let payer enter amount"
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                Text(
                    text = error,
                    style = MLinkTypography.BodySmall,
                    color = MLinkColors.Red500
                )
            }

            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
            MLHorizontalDivider()
            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

            // ── Account selection header (collapsible) ────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { accountsExpanded = !accountsExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedAccount != null && !accountsExpanded) {
                    val isMobileMoney = selectedAccount.type == AccountType.MOBILE_MONEY
                    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900
                    val avatarBg = when {
                        isMobileMoney && isDark -> MLinkColors.Yellow800.copy(alpha = 0.3f)
                        isMobileMoney -> MLinkColors.Yellow100
                        isDark -> MLinkColors.Blue800.copy(alpha = 0.3f)
                        else -> MLinkColors.Blue50
                    }
                    val avatarText = when {
                        isMobileMoney && isDark -> MLinkColors.Yellow100
                        isMobileMoney -> MLinkColors.Yellow800
                        isDark -> MLinkColors.Blue200
                        else -> MLinkColors.Blue800
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.size(32.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(avatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = accountInitials(selectedAccount.providerName),
                                    style = MLinkTypography.Caption,
                                    fontWeight = FontWeight.Bold,
                                    color = avatarText
                                )
                            }
                            val flag = countryFlagEmoji(selectedAccount.countryCode)
                            if (flag.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, MaterialTheme.colorScheme.background, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = flag, fontSize = 8.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                        Column {
                            Text(
                                text = selectedAccount.accountLabel ?: selectedAccount.providerName,
                                style = MLinkTypography.BodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "•••• ${selectedAccount.number}",
                                style = MLinkTypography.Caption,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Choose account to receive money",
                        style = MLinkTypography.BodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
                Icon(
                    painter = if (accountsExpanded) MLinkIcons.ExpandUp() else MLinkIcons.ExpandDown(),
                    contentDescription = if (accountsExpanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            // ── Account list ──────────────────────────────────────
            AnimatedVisibility(visible = accountsExpanded) {
                Column {
                    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                    when {
                        isLoadingAccounts -> {
                            Column(modifier = Modifier.padding(vertical = MLinkSpacing.Small)) {
                                repeat(3) { AccountRowSkeleton() }
                            }
                        }
                        accounts.isEmpty() -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = MLinkSpacing.Medium),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    painter = MLinkIcons.CreditCard(),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                                Text(
                                    text = "No accounts added yet",
                                    style = MLinkTypography.Body,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        else -> {
                            accounts.take(MAX_VISIBLE_ACCOUNTS).forEach { account ->
                                AccountRow(
                                    account = account,
                                    selected = selectedAccount?.id == account.id,
                                    onClick = {
                                        onSelectAccount(
                                            if (selectedAccount?.id == account.id) null else account
                                        )
                                    }
                                )
                            }
                            if (accounts.size > MAX_VISIBLE_ACCOUNTS) {
                                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                                Text(
                                    text = "Show more (${accounts.size - MAX_VISIBLE_ACCOUNTS} more)",
                                    style = MLinkTypography.BodyMedium,
                                    color = MLinkColors.Green500,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .clickable(onClick = onShowMoreAccounts)
                                        .padding(vertical = MLinkSpacing.Small)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
        }
    }
}

@Composable
private fun AccountRowSkeleton() {
    val shimmer = shimmerBrush()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MLinkSpacing.Small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(shimmer))
        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.fillMaxWidth(0.65f).height(16.dp).clip(RoundedCornerShape(4.dp)).background(shimmer))
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth(0.48f).height(12.dp).clip(RoundedCornerShape(4.dp)).background(shimmer))
            Spacer(modifier = Modifier.height(3.dp))
            Box(modifier = Modifier.fillMaxWidth(0.36f).height(12.dp).clip(RoundedCornerShape(4.dp)).background(shimmer))
        }
        Box(modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(shimmer))
    }
}

@Composable
private fun AccountRow(account: Account, selected: Boolean, onClick: () -> Unit) {
    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900
    val isMobileMoney = account.type == AccountType.MOBILE_MONEY
    val avatarBg = when {
        isMobileMoney && isDark -> MLinkColors.Yellow800.copy(alpha = 0.3f)
        isMobileMoney -> MLinkColors.Yellow100
        isDark -> MLinkColors.Blue800.copy(alpha = 0.3f)
        else -> MLinkColors.Blue50
    }
    val avatarText = when {
        isMobileMoney && isDark -> MLinkColors.Yellow100
        isMobileMoney -> MLinkColors.Yellow800
        isDark -> MLinkColors.Blue200
        else -> MLinkColors.Blue800
    }
    val selectedBg = if (isDark) MLinkColors.Green500.copy(alpha = 0.15f) else MLinkColors.Green50

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MLinkShapes.Medium)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MLinkColors.Green500 else MaterialTheme.colorScheme.outlineVariant,
                shape = MLinkShapes.Medium
            )
            .background(
                color = if (selected) selectedBg else MaterialTheme.colorScheme.surface,
                shape = MLinkShapes.Medium
            )
            .clickable(onClick = onClick)
            .padding(MLinkSpacing.Small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(44.dp)) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = accountInitials(account.providerName),
                    style = MLinkTypography.BodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = avatarText
                )
            }
            val flag = countryFlagEmoji(account.countryCode)
            if (flag.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = flag, fontSize = 9.sp)
                }
            }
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
            Text(
                text = "•••• ${account.number}",
                style = MLinkTypography.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (selected) {
            Icon(
                painter = MLinkIcons.Check(),
                contentDescription = "Selected",
                tint = MLinkColors.Green500,
                modifier = Modifier.size(20.dp)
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
    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
}

private fun accountInitials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "??"
    }
}
