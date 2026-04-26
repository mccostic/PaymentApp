package org.mypayment.gh.feature.dashboard.presentation.tabs


import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import org.koin.compose.viewmodel.koinViewModel
import org.mypayment.gh.feature.request.presentation.CreateRequestIntent
import org.mypayment.gh.feature.request.presentation.CreateRequestScreen
import org.mypayment.gh.feature.request.presentation.CreateRequestViewModel

@Composable
fun CreateRequestTab(
    onNavigateToAddAccount: () -> Unit,
    onNavigateToShare: (String, String, Boolean, String, Long, String, String) -> Unit,
    pendingRequestAccountId: Long? = null,
    onPendingAccountConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: CreateRequestViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(pendingRequestAccountId) {
        if (pendingRequestAccountId != null) {
            viewModel.sendIntent(CreateRequestIntent.SelectAccount(pendingRequestAccountId))
            onPendingAccountConsumed()
        }
    }

    CreateRequestScreen(
        state = state,
        effect = viewModel.effect,
        commonEffect = viewModel.commonEffect,
        action = viewModel::sendIntent,
        onNavigateToAddAccount = onNavigateToAddAccount,
        onNavigateToShare = onNavigateToShare,
        modifier = modifier
    )
}