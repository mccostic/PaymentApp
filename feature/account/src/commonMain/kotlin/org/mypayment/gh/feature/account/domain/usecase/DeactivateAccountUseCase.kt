package org.mypayment.gh.feature.account.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.mypayment.gh.feature.account.domain.AccountRepository

/**
 * Deactivates an account. Use a single instance, so that every screen holding a list of
 * accounts can watch [deactivatedIds] and drop the ones that are gone.
 */
class DeactivateAccountUseCase(private val repository: AccountRepository) {

    private val _deactivatedIds = MutableStateFlow(emptySet<Long>())
    val deactivatedIds: StateFlow<Set<Long>> = _deactivatedIds.asStateFlow()

    suspend operator fun invoke(id: Long): ApiResult<Unit> =
        repository.deactivateAccount(id.toInt())
            .onSuccess { _deactivatedIds.update { ids -> ids + id } }
}
