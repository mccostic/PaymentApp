package org.mypayment.gh.feature.history.presentation

import org.mypayment.gh.feature.history.domain.model.Transaction

sealed interface HistoryIntent {
    data class Load(val refresh: Boolean = false) : HistoryIntent
    object LoadMore : HistoryIntent
}

sealed interface HistoryEffect

data class HistoryState(
    val transactions: List<Transaction> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val hasNextPage: Boolean = false,
    /** ISO code of the signed-in user's country, for the flag on the empty state. */
    val countryCode: String = DEFAULT_COUNTRY_CODE
)
