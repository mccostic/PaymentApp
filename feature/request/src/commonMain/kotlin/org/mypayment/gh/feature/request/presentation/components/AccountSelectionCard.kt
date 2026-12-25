package org.mypayment.gh.feature.request.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.*
import org.jetbrains.compose.resources.stringResource
import org.mypayment.gh.feature.account.domain.model.Account
import org.mypayment.gh.feature.account.domain.model.AccountType
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.add_account
import paymentapp.core.designsystem.generated.resources.add_account_title
import paymentapp.core.designsystem.generated.resources.choose_receiving_account
import paymentapp.core.designsystem.generated.resources.no_accounts_added
import paymentapp.core.designsystem.generated.resources.select_account_to_receive
import paymentapp.core.designsystem.generated.resources.selected

@Composable
fun AccountSelectionCard(
    accounts: List<Account>,
    selectedAccount: Account?,
    onSelectAccount: (Account?) -> Unit,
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
                text = stringResource(Res.string.choose_receiving_account),
                style = MLinkTypography.BodyLarge,
                color = MLinkColors.Gray900
            )
            MLIconButton(
                onClick = onAddAccount,
                backgroundColor = MLinkColors.Green500
            ) {
                Icon(
                    painter = MLinkIcons.Plus(),
                    contentDescription = stringResource(Res.string.add_account),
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
                    text = stringResource(Res.string.no_accounts_added),
                    style = MLinkTypography.Body,
                    color = MLinkColors.Gray500
                )
                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                MLPrimaryButton(
                    text = stringResource(Res.string.add_account_title),
                    onClick = onAddAccount
                )
            }
        } else {
            if (selectedAccount == null) {
                InfoBanner(
                    message = stringResource(Res.string.select_account_to_receive),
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
                        onClick = {
                            onSelectAccount(
                                if (selectedAccount?.id == account.id) null else account
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                }
            }
        }
    }
}

@Composable
private fun AccountItem(
    account: Account,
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
                contentDescription = stringResource(Res.string.selected),
                tint = MLinkColors.Green500,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
