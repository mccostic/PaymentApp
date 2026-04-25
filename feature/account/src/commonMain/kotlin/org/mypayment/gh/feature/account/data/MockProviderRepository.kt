package org.mypayment.gh.feature.account.data

import com.mypayment.gh.core.network.ApiResult
import org.mypayment.gh.feature.account.domain.ProviderRepository
import org.mypayment.gh.feature.account.domain.model.Provider
import org.mypayment.gh.feature.account.domain.model.ProviderType

class MockProviderRepository : ProviderRepository {
    private val providers = listOf(
        Provider(1, "MTN Mobile Money", ProviderType.MOBILE_MONEY),
        Provider(2, "Telecel Cash", ProviderType.MOBILE_MONEY),
        Provider(3, "AirtelTigo Money", ProviderType.MOBILE_MONEY),
        Provider(4, "GCB Bank", ProviderType.BANK),
        Provider(5, "Zenith Bank", ProviderType.BANK),
        Provider(6, "Stanbic Bank", ProviderType.BANK),
        Provider(7, "Fidelity Bank", ProviderType.BANK),
        Provider(8, "Ecobank", ProviderType.BANK)
    )

    override suspend fun getProviders(type: ProviderType?): ApiResult<List<Provider>> {
        val result = if (type == null) providers else providers.filter { it.type == type }
        return ApiResult.Success(result)
    }
}
