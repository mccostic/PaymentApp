package org.mypayment.gh.feature.share.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialogHost
import com.mypayment.gh.core.designsystem.MLCard
import com.mypayment.gh.core.designsystem.MLGreenButton
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLSecondaryButton
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkIcons.Copy
import com.mypayment.gh.core.designsystem.MLinkIcons.QRCode
import com.mypayment.gh.core.designsystem.MLinkIcons.Send
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.util.currencySymbol
import com.mypayment.gh.core.mvi.CommonEffect
import com.mypayment.gh.core.mvi.toUserMessage
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.amount_to_be_entered
import paymentapp.core.designsystem.generated.resources.back
import paymentapp.core.designsystem.generated.resources.copy_link
import paymentapp.core.designsystem.generated.resources.payment_for
import paymentapp.core.designsystem.generated.resources.payment_link
import paymentapp.core.designsystem.generated.resources.qr_code
import paymentapp.core.designsystem.generated.resources.save
import paymentapp.core.designsystem.generated.resources.share_as_link
import paymentapp.core.designsystem.generated.resources.share_as_link_subtitle
import paymentapp.core.designsystem.generated.resources.share_as_qr
import paymentapp.core.designsystem.generated.resources.share_as_qr_subtitle
import paymentapp.core.designsystem.generated.resources.share_link
import paymentapp.core.designsystem.generated.resources.share_qr
import paymentapp.core.designsystem.generated.resources.share_request_title

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharePaymentScreen(
    state: SharePaymentState,
    commonEffect: Flow<CommonEffect>,
    action: (SharePaymentIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.share_request_title),
                        style = MLinkTypography.Heading3,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = MLinkIcons.ArrowLeft(),
                            contentDescription = stringResource(Res.string.back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MLinkSpacing.Large, vertical = MLinkSpacing.Small),
            verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
        ) {
            PaymentSummaryCard(
                amount = state.amount,
                allowPayerAmount = state.allowPayerAmount,
                description = state.description,
                accountName = state.account?.displayName.orEmpty(),
                currency = state.currency.orEmpty()
            )

            ShareMethodSelection(
                method = state.selectedMethod,
                onSelectLink = { action(SharePaymentIntent.SelectLinkMethod) },
                onSelectQR = { action(SharePaymentIntent.SelectQRMethod) }
            )

            if (state.selectedMethod == ShareMethod.LINK) {
                LinkSharingCard(
                    paymentLink = state.paymentLink,
                    onCopyLink = { action(SharePaymentIntent.CopyLink) },
                    onShareLink = { action(SharePaymentIntent.ShareLink) },
                )
            }

            if (state.selectedMethod == ShareMethod.QR_CODE) {
                QRCodeSharingCard(
                    isLoading = state.loading,
                    qrCodeBitmap = state.bitmap,
                    onSaveQR = { action(SharePaymentIntent.SaveQRCode) },
                    onShareQR = { action(SharePaymentIntent.ShareQRCode) },
                )
            }
        }
    }

    ErrorDialogHost(events = commonEffect) { it.toUserMessage() }
}

@Composable
private fun PaymentSummaryCard(
    amount: String,
    currency: String,
    allowPayerAmount: Boolean,
    description: String,
    accountName: String
) {
    MLCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
        ) {
            Text(
                text = if (allowPayerAmount) {
                    stringResource(
                        Res.string.amount_to_be_entered
                    )
                } else {
                    "${if (currency.isNotBlank()) currencySymbol(currency) else ""}$amount"
                },
                style = MLinkTypography.Heading1,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(MLinkSpacing.Small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.payment_for),
                    style = MLinkTypography.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = accountName,
                    style = MLinkTypography.BodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (description.isNotBlank()) {
                MLHorizontalDivider()
                Text(
                    text = description,
                    style = MLinkTypography.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ShareMethodSelection(
    method: ShareMethod,
    onSelectLink: () -> Unit,
    onSelectQR: () -> Unit
) {
    val items = listOf(
        ShareMethodItem(
            method = ShareMethod.LINK,
            title = stringResource(Res.string.share_as_link),
            subtitle = stringResource(Res.string.share_as_link_subtitle),
            icon = Send(),
            onClick = onSelectLink
        ),
        ShareMethodItem(
            method = ShareMethod.QR_CODE,
            title = stringResource(Res.string.share_as_qr),
            subtitle = stringResource(Res.string.share_as_qr_subtitle),
            icon = QRCode(),
            onClick = onSelectQR
        )
    )

    Column(verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)) {
        items.forEach { item ->
            MLSelectableCard(
                isSelected = method == item.method,
                onClick = item.onClick,
                iconPainter = item.icon,
                title = item.title,
                subtitle = item.subtitle
            )
        }
    }
}

@Composable
fun MLSelectableCard(
    isSelected: Boolean,
    onClick: () -> Unit,
    iconPainter: Painter,
    title: String,
    subtitle: String
) {
    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900

    val background = when {
        isSelected && isDark -> MLinkColors.Green500.copy(alpha = 0.15f)
        isSelected -> MLinkColors.Green50
        isDark -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surface
    }
    val border = if (isSelected) MLinkColors.Green500 else MaterialTheme.colorScheme.outlineVariant
    val iconTint = if (isSelected) MLinkColors.Green500 else MaterialTheme.colorScheme.onSurfaceVariant
    val titleColor = if (isSelected) MLinkColors.Green600 else MaterialTheme.colorScheme.onSurface
    val subtitleColor = if (isSelected) MLinkColors.Green600.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant

    MLCard(
        onClick = onClick,
        backgroundColor = background,
        borderColor = border,
        paddingValues = PaddingValues(horizontal = MLinkSpacing.MediumLarge, vertical = MLinkSpacing.Small)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.XXSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = iconPainter,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
            Column(Modifier.weight(1f)) {
                Text(text = title, style = MLinkTypography.BodyLarge, color = titleColor)
                Text(text = subtitle, style = MLinkTypography.BodySmall, color = subtitleColor)
            }
        }
    }
}

@Composable
private fun LinkSharingCard(
    paymentLink: String,
    onCopyLink: () -> Unit,
    onShareLink: () -> Unit,
) {
    MLCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
        ) {
            Text(
                text = stringResource(Res.string.payment_link),
                style = MLinkTypography.BodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MLinkShapes.Small
            ) {
                Text(
                    text = paymentLink,
                    style = MLinkTypography.Caption.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily.Monospace
                    ),
                    modifier = Modifier.padding(vertical = MLinkSpacing.Small, horizontal = MLinkSpacing.XSmall)
                )
            }

            Spacer(modifier = Modifier.height(MLinkSpacing.Small))

            MLGreenButton(
                text = stringResource(Res.string.copy_link),
                onClick = onCopyLink,
                icon = {
                    Icon(
                        painter = Copy(),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            MLSecondaryButton(
                text = stringResource(Res.string.share_link),
                onClick = onShareLink,
                icon = {
                    Icon(
                        painter = Send(),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }
    }
}

@Suppress("unused")
@Composable
private fun QRCodeSharingCard(
    qrCodeBitmap: ImageBitmap?,
    onSaveQR: () -> Unit,
    onShareQR: () -> Unit,
    isLoading: Boolean
) {
    MLCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MLinkSpacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Small)
        ) {
            Surface(
                modifier = Modifier.size(150.dp),
                color = MaterialTheme.colorScheme.surface,
                shape = MLinkShapes.Medium,
                shadowElevation = 1.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MLinkSpacing.Large),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrCodeBitmap != null) {
                        Image(
                            bitmap = qrCodeBitmap,
                            contentDescription = stringResource(Res.string.qr_code),
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            color = MLinkColors.Green500
                        )
                    }
                }
            }

            MLGreenButton(text = stringResource(Res.string.save), onClick = onSaveQR)

            MLSecondaryButton(
                text = stringResource(Res.string.share_qr),
                onClick = onShareQR,
                icon = {
                    Icon(
                        painter = Send(),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }
    }
}

data class ShareMethodItem(
    val method: ShareMethod,
    val title: String,
    val subtitle: String,
    val icon: Painter,
    val onClick: () -> Unit
)
