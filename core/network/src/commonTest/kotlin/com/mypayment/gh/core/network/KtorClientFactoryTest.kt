package com.mypayment.gh.core.network

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

private class RecordingEngine(
    private val requests: MutableList<HttpRequestData>
) : HttpClientEngineFactory<MockEngineConfig> {
    override fun create(block: MockEngineConfig.() -> Unit) = MockEngine(
        MockEngineConfig().apply {
            addHandler { request ->
                requests.add(request)
                respond("ok")
            }
            block()
        }
    )
}

class KtorClientFactoryTest {

    @Test
    fun `requests carry the api key and the current token`() = runTest {
        val requests = mutableListOf<HttpRequestData>()
        val tokens = TokenRepositoryImpl(InMemoryTokenStore())
        val client = KtorClientFactory("https://x", "key", tokens).create(RecordingEngine(requests))

        assertEquals("ok", client.get("https://x/a").bodyAsText())
        tokens.save("token", null)
        client.get("https://x/b")

        assertEquals("key", requests[0].headers["x-api-key"])
        assertNull(requests[0].headers[HttpHeaders.Authorization])
        assertEquals("Bearer token", requests[1].headers[HttpHeaders.Authorization])
    }

    @Test
    fun `the platform engine is used unless another is given`() {
        val client = KtorClientFactory("https://x", "key", TokenRepositoryImpl(InMemoryTokenStore())).create()

        assertFalse(client.engine is MockEngine)
        client.close()
    }
}
