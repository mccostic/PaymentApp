package org.mypayment.gh.feature.auth.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.mypayment.gh.feature.auth.domain.DetectCountryUseCase

private const val COUNTRY_BY_IP_URL = "https://api.country.is/"
private const val TIMEOUT_MILLIS = 3_000L

/**
 * Looks up the country of the device's public IP address, using a third-party service.
 *
 * [http] must be a plain client: the app's own API client adds our API key and the
 * user's token to every request, which must not be sent to anyone else.
 */
class IpDetectCountryUseCase(private val http: HttpClient) : DetectCountryUseCase {

    override suspend fun invoke(): String? = withTimeoutOrNull(TIMEOUT_MILLIS) {
        try {
            val body = http.get(COUNTRY_BY_IP_URL).bodyAsText()
            Json.parseToJsonElement(body).jsonObject["country"]?.jsonPrimitive?.content
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Only a convenience: the screen keeps its default country.
            null
        }
    }
}
