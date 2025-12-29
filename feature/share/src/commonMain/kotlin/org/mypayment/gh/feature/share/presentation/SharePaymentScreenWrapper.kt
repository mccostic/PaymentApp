package org.mypayment.gh.feature.share.presentation

import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.mypayment.gh.core.mvi.CommonEffect
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.mypayment.gh.feature.share.platform.ClipboardManager
import org.mypayment.gh.feature.share.platform.FileManager
import org.mypayment.gh.feature.share.platform.ShareManager
import kotlin.time.Clock

@Composable
fun SharePaymentScreenWrapper(
    state: SharePaymentState,
    effect: Flow<SharePaymentEffect>,
    commonEffect: Flow<CommonEffect>,
    action: (SharePaymentIntent) -> Unit,
    clipboardManager: ClipboardManager,
    shareManager: ShareManager,
    fileManager: FileManager,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        effect.collect { eff ->
            when (eff) {
                is SharePaymentEffect.NavigateBack -> {
                    onNavigateBack()
                }
                is SharePaymentEffect.ShowSuccess -> {
                    scope.launch {
                        snackBarHostState.showSnackbar(eff.message)
                    }
                }
                is SharePaymentEffect.ShowError -> {
                    scope.launch {
                        snackBarHostState.showSnackbar(eff.message)
                    }
                }
                is SharePaymentEffect.CopyToClipboard -> {
                    clipboardManager.copyToClipboard(eff.text)
                }
                is SharePaymentEffect.ShareContent -> {
                    shareManager.shareText(eff.text, eff.title)
                }
                is SharePaymentEffect.SaveImage -> {
                    val success = fileManager.saveImageToGallery(
                        eff.qrCodeBitmap,
                        "MoneyLink_QR_${Clock.System.now().toEpochMilliseconds()}.png"
                    )
                    scope.launch {
                        snackBarHostState.showSnackbar(
                            if (success) "QR code saved" else "Failed to save QR code"
                        )
                    }
                }
                is SharePaymentEffect.ShareImage -> {
                    shareManager.shareImage(eff.qrCodeBitmap, "Payment QR Code")
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { padding ->
        SharePaymentScreen(
            state = state,
            commonEffect = commonEffect,
            action = action,
            onNavigateBack = onNavigateBack,
            modifier = modifier
        )
    }
}
