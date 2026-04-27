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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLCard
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLPrimaryButton
import com.mypayment.gh.core.designsystem.MLSecondaryButton
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkIcons.Copy
import com.mypayment.gh.core.designsystem.MLinkIcons.QRCode
import com.mypayment.gh.core.designsystem.MLinkIcons.Send
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharePaymentScreen(
    state: SharePaymentState,
    commonEffect: Flow<CommonEffect>,
    action: (SharePaymentIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        commonEffect.collect { effect ->
            when (effect) {
                is CommonEffect.Toast -> println("Toast: ${effect.message}")
                is CommonEffect.NetworkIssue -> println("Network issue")
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Share Payment Request",
                        style = MLinkTypography.Heading3
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = MLinkIcons.ArrowLeft(),
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MLinkColors.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .background(MLinkColors.Gray50)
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
                text = if (allowPayerAmount) "Amount to be entered" else "$currency$amount",
                style = MLinkTypography.Heading1.copy(color = MLinkColors.Gray900),
                textAlign = TextAlign.Center
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(MLinkSpacing.Small),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Payment for",
                    style = MLinkTypography.Body.copy(color = MLinkColors.Gray600)
                )
                Text(
                    text = accountName,
                    style = MLinkTypography.BodyLarge.copy(color = MLinkColors.Gray900)
                )
            }

            if (description.isNotBlank()) {
                MLHorizontalDivider()
                Text(
                    text = description,
                    style = MLinkTypography.Body.copy(color = MLinkColors.Gray700),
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
            title = "Share as link",
            subtitle = "Copy or share payment link",
            icon  = Send(),
            onClick = onSelectLink
        ),
        ShareMethodItem(
            method = ShareMethod.QR_CODE,
            title = "Share as QR code",
            subtitle = "Scan this QR code to make a payment",
            icon  = QRCode(),
            onClick = onSelectQR
        )
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
    ) {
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
    val background = if (isSelected) MLinkColors.Green50 else MLinkColors.Gray50
    val border = if (isSelected) MLinkColors.Green200 else MLinkColors.Gray200
    val primaryColor = if (isSelected) MLinkColors.Green600 else MLinkColors.Gray600
    val secondaryColor = if (isSelected) MLinkColors.Green700 else MLinkColors.Gray700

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
                tint = primaryColor,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.width(MLinkSpacing.Medium))

            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MLinkTypography.BodyLarge,
                    color = primaryColor
                )
                Text(
                    text = subtitle,
                    style = MLinkTypography.BodySmall,
                    color = secondaryColor
                )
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
    Column(
        verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
    ) {
        MLCard(
           /* backgroundColor = MLinkColors.Green50,
            borderColor = MLinkColors.Green200*/
           ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.Large),
                verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
            ) {
                Text(
                    text = "Payment link",
                    style = MLinkTypography.BodyLarge.copy(color = MLinkColors.Gray900)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MLinkColors.Gray50,
                    shape = MLinkShapes.Small
                ) {
                    Text(
                        text = paymentLink,
                        style = MLinkTypography.Caption.copy(
                            color = MLinkColors.Gray600,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        ),
                        modifier = Modifier.padding(vertical = MLinkSpacing.Small, horizontal =  MLinkSpacing.XSmall)
                    )
                }

                Spacer(modifier = Modifier.height(MLinkSpacing.Small))

                MLPrimaryButton(
                    text = "Copy link",
                    onClick = onCopyLink,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 1.dp
                    ),
                    icon = {
                        Icon(
                            painter = Copy(),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )

                MLSecondaryButton(
                    text = "Share link",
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
}

@Suppress("unused")
@Composable
private fun QRCodeSharingCard(
    qrCodeBitmap: ImageBitmap?,
    onSaveQR: () -> Unit,
    onShareQR: () -> Unit,
    isLoading: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
    ) {
        MLCard(
          /*  backgroundColor = MLinkColors.Green50,
            borderColor = MLinkColors.Green200*/
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.Large),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Small)
            ) {
                Surface(
                    modifier = Modifier.size(150.dp),
                    color = MLinkColors.White,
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
                                contentDescription = "QR Code",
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

                MLPrimaryButton(
                    text = "Save",
                    onClick = onSaveQR,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 1.dp
                    )
                )

                MLSecondaryButton(
                    text = "Share QR code",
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
}

data class ShareMethodItem(
    val method: ShareMethod,
    val title: String,
    val subtitle: String,
    val icon: Painter,
    val onClick: () -> Unit
)
