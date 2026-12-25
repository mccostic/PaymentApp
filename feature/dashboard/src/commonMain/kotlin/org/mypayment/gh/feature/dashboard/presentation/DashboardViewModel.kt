package org.mypayment.gh.feature.dashboard.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException

class DashboardViewModel : MviViewModel<DashboardIntent, DashboardState, DashboardEffect>(
    initialState = DashboardState()
) {
    override suspend fun handleIntent(intent: DashboardIntent) {
        when (intent) {
            is DashboardIntent.SelectTab -> setState { copy(selectedTab = intent.tab) }
            is DashboardIntent.SetPendingAccount -> setState { copy(pendingRequestAccountId = intent.accountId) }
            DashboardIntent.ClearPendingAccount -> setState { copy(pendingRequestAccountId = null) }
        }
    }

    // Nothing on the dashboard itself calls the backend.
    override fun onBusinessError(e: BusinessException) = Unit
}
