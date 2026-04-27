package org.mypayment.gh.feature.history.presentation

import org.mypayment.gh.feature.history.domain.model.Transaction

sealed interface HistoryIntent {
    data class Load(val refresh: Boolean = false) : HistoryIntent
}

sealed interface HistoryEffect

data class HistoryState(
    val transactions: List<Transaction> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = true
)
