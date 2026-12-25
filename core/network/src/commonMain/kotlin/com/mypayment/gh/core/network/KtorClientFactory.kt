package com.mypayment.gh.core.network

import io.ktor.client.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.plugins.plugin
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
    /** [engineFactory] is the platform's own, except in tests. */
    fun create(engineFactory: HttpClientEngineFactory<*> = engine()): HttpClient {
        val client = HttpClient(engineFactory) {
            expectSuccess = true

            install(DefaultRequest) {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
                header("x-api-key", apiKey)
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
        }

        // Read the token fresh on every request so logout/re-login always uses
        // the current token rather than a value cached by Ktor's Auth plugin.
        client.plugin(HttpSend).intercept { request ->
            val access = tokens.access()
            if (access != null) {
                request.headers["Authorization"] = "Bearer $access"
            }
            execute(request)
        }

        return client
    }
}

expect fun engine(): HttpClientEngineFactory<*>
