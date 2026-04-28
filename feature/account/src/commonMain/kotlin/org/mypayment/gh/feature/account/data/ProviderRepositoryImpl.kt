package org.mypayment.gh.feature.account.data

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.mypayment.gh.feature.account.data.model.ProvidersResponse
import org.mypayment.gh.feature.account.domain.ProviderRepository
import org.mypayment.gh.feature.account.domain.model.Provider
import org.mypayment.gh.feature.account.domain.model.ProviderType

class ProviderRepositoryImpl(
    private val http: HttpClient,
    private val base: String
) : ProviderRepository {

    private val cache = mutableMapOf<ProviderType?, List<Provider>>()

    override suspend fun getProviders(type: ProviderType?): ApiResult<List<Provider>> {
        cache[type]?.let { return ApiResult.Success(it) }
        return safeApiCall(Dispatchers.IO) {
            val response: ProvidersResponse = http.get("$base/api/providers") {
                type?.let { parameter("type", it.toApiString()) }
            }.body()
            val providers = response.providers.orEmpty().map { dto ->
                Provider(
                    id = dto.id,
                    name = dto.name,
                    type = if (dto.type == "mobile_money") ProviderType.MOBILE_MONEY else ProviderType.BANK,
                    currency = dto.currency.orEmpty(),
                    countryCode = dto.countryCode.orEmpty()
                )
            }
            cache[type] = providers
            providers
        }
    }

    private fun ProviderType.toApiString() = when (this) {
        ProviderType.BANK -> "bank"
        ProviderType.MOBILE_MONEY -> "mobile_money"
    }
}
