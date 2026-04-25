package org.mypayment.gh.feature.account.domain

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.model.Provider
import org.mypayment.gh.feature.account.domain.model.ProviderType

interface ProviderRepository {
    suspend fun getProviders(type: ProviderType? = null): ApiResult<List<Provider>>
}
