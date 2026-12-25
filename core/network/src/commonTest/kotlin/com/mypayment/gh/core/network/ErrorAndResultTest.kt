package com.mypayment.gh.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class ErrorAndResultTest {

    private suspend fun call(status: HttpStatusCode) = safeApiCall(Dispatchers.Default) {
        HttpClient(MockEngine { respond("""{"message":"why"}""", status) }) { expectSuccess = true }.get("https://x")
        Unit
    }.exceptionOrNull()

    @Test
    fun `http statuses map to their errors with the server message`() = runTest {
        assertEquals("why", assertIs<AppException.Unauthorized>(call(HttpStatusCode.Unauthorized)).serverMessage)
        assertIs<AppException.Forbidden>(call(HttpStatusCode.Forbidden))
        assertIs<AppException.NotFound>(call(HttpStatusCode.NotFound))
        assertEquals(500, assertIs<AppException.Server>(call(HttpStatusCode.InternalServerError)).statusCode)
    }

    @Test
    fun `other failures are bucketed`() {
        assertIs<AppException.Network>(ErrorMapper.fromThrowable(UnresolvedAddressException()))
        assertIs<AppException.Parsing>(ErrorMapper.fromThrowable(SerializationException("bad")))
        assertIs<AppException.Unknown>(ErrorMapper.fromThrowable(IllegalStateException()))
        assertFailsWith<CancellationException> { ErrorMapper.fromThrowable(CancellationException("stop")) }
    }

    @Test
    fun `result helpers see success and error`() {
        val error = AppException.Unknown()
        val seen = mutableListOf<Any>()

        ApiResult.Success(1).onSuccess { seen.add(it) }.onError { seen.add(it) }
        ApiResult.Error(error).onSuccess<Nothing> { seen.add(it) }.onError { seen.add(it) }

        assertEquals(listOf<Any>(1, error), seen)
        assertEquals(1, ApiResult.Success(1).getOrNull())
        assertNull(ApiResult.Success(1).exceptionOrNull())
        assertNull(ApiResult.Error(error).getOrNull())
    }
}
