package org.mypayment.gh.feature.account.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account

interface UpdateAccountUseCase {
    suspend operator fun invoke(
        id: Int,
        isDefault: Boolean? = null,
        isActive: Boolean? = null,
        accountLabel: String? = null
    ): ApiResult<Account>
}

class UpdateAccountUseCaseImpl(
    private val repository: AccountRepository
) : UpdateAccountUseCase {
    override suspend fun invoke(
        id: Int,
        isDefault: Boolean?,
        isActive: Boolean?,
        accountLabel: String?
    ): ApiResult<Account> = repository.updateAccount(
        id = id,
        isDefault = isDefault,
        isActive = isActive,
        accountLabel = accountLabel
    )
}
