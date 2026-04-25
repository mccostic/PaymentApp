package org.mypayment.gh.feature.account.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.model.Account

interface AddAccountUseCase {
    suspend operator fun invoke(
        providerId: Int,
        accountNumber: String,
        accountLabel: String? = null,
        accountHolderName: String? = null,
        isDefault: Boolean = false
    ): ApiResult<Account>
}

class AddAccountUseCaseImpl(
    private val repository: AccountRepository
) : AddAccountUseCase {
    override suspend fun invoke(
        providerId: Int,
        accountNumber: String,
        accountLabel: String?,
        accountHolderName: String?,
        isDefault: Boolean
    ): ApiResult<Account> = repository.addAccount(
        providerId = providerId,
        accountNumber = accountNumber,
        accountLabel = accountLabel,
        accountHolderName = accountHolderName,
        isDefault = isDefault
    )
}
