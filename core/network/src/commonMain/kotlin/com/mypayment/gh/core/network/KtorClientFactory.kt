package com.mypayment.gh.core.network

import io.ktor.client.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class KtorClientFactory(
    private val host: String,
    private val apiKey: String,
    private val tokens: TokenRepository
) {
    fun create(): HttpClient = HttpClient(engine()) {
        expectSuccess = true

        install(DefaultRequest) {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)

            // Add API Key here
            header("x-api-key", apiKey)

            // If your API expects Authorization instead:
            // header("Authorization", "Bearer $apiKey")
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    encodeDefaults = true
                    explicitNulls = false
                }
            )
        }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("KTOR: $message")
                }
            }
            level = LogLevel.ALL
        }

        install(Auth) {
            bearer {
                loadTokens {
                    val access = tokens.access()
                    val refresh = tokens.refresh()
                    access?.let { BearerTokens(it, refresh ?: "") }
                }

                sendWithoutRequest { req ->
                    req.url.host == host
                }

                refreshTokens { null }
            }
        }
    }
}

expect fun engine(): HttpClientEngineFactory<*>