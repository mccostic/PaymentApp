package org.mypayment.gh.feature.auth.domain

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.TokenRepository
import com.mypayment.gh.core.network.UserStore
import com.mypayment.gh.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class LogoutUseCase(
    private val http: HttpClient,
    private val base: String,
    private val tokens: TokenRepository,
    private val userStore: UserStore
) {
    suspend fun invoke(): ApiResult<Unit> = safeApiCall(Dispatchers.IO) {
        http.post("$base/api/auth/logout") {
            contentType(ContentType.Application.Json)
        }
        tokens.clear()
        userStore.clear()
    }
}
