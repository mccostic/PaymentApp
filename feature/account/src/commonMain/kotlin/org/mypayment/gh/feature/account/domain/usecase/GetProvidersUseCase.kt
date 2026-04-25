package org.mypayment.gh.feature.account.domain.usecase

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.ProviderRepository
import org.mypayment.gh.feature.account.domain.model.Provider
import org.mypayment.gh.feature.account.domain.model.ProviderType

class GetProvidersUseCaseImpl(
    private val repo: ProviderRepository
) : GetProvidersUseCase {
    override suspend fun invoke(type: ProviderType?): ApiResult<List<Provider>> = repo.getProviders(type)
}

interface GetProvidersUseCase {
    suspend fun invoke(type: ProviderType? = null): ApiResult<List<Provider>>
}
