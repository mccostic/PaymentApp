package org.mypayment.gh.feature.dashboard

import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.dashboard.presentation.DashboardIntent
import org.mypayment.gh.feature.dashboard.presentation.DashboardViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DashboardViewModelTest : ViewModelTest() {

    @Test
    fun `tab and pending account are tracked`() = runTest {
        val viewModel = DashboardViewModel()

        viewModel.sendIntent(DashboardIntent.SelectTab(2))
        viewModel.sendIntent(DashboardIntent.SetPendingAccount(7))
        assertEquals(2, viewModel.state.value.selectedTab)
        assertEquals(7L, viewModel.state.value.pendingRequestAccountId)

        viewModel.sendIntent(DashboardIntent.ClearPendingAccount)
        assertNull(viewModel.state.value.pendingRequestAccountId)
    }
}
