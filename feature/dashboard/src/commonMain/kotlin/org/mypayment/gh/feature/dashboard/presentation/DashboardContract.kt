package org.mypayment.gh.feature.dashboard.presentation

sealed interface DashboardIntent {
    data class SelectTab(val tab: Int) : DashboardIntent
    data class SetPendingAccount(val accountId: Long) : DashboardIntent
    object ClearPendingAccount : DashboardIntent
}

sealed interface DashboardEffect

data class DashboardState(
    val selectedTab: Int = 0,
    val pendingRequestAccountId: Long? = null
)
