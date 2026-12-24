package org.mypayment.gh.feature.account.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.mypayment.gh.feature.account.domain.AccountRepository

/**
 * Deactivates or reactivates an account. Use a single instance, so that every screen holding
 * a list of accounts can watch [activeChanges] and stay up to date.
 */
class SetAccountActiveUseCase(private val repository: AccountRepository) {

    private val _activeChanges = MutableStateFlow(emptyMap<Long, Boolean>())

    /** Account id to whether it is now active, for accounts changed since the app started. */
    val activeChanges: StateFlow<Map<Long, Boolean>> = _activeChanges.asStateFlow()

    suspend operator fun invoke(id: Long, isActive: Boolean): ApiResult<Unit> =
        repository.setAccountActive(id.toInt(), isActive)
            .onSuccess { _activeChanges.update { changes -> changes + (id to isActive) } }
}
