package com.mypayment.gh.core.network

import com.mypayment.gh.core.network.model.PaginationDto
import com.mypayment.gh.core.network.model.PaginationInfo
import com.mypayment.gh.core.network.model.defaultPagination
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class PaginationAndExceptionTest {

    @Test
    fun `pagination is read from the backend field names`() {
        val body = """{"page":2,"per_page":10,"total":35,"total_pages":4,"has_next":true,"has_prev":true}"""

        val dto = Json.decodeFromString<PaginationDto>(body)

        assertEquals(PaginationInfo(2, 10, 35, 4, hasNext = true, hasPrev = true), dto.toInfo())
        assertEquals(dto, Json.decodeFromString<PaginationDto>(Json.encodeToString(PaginationDto.serializer(), dto)))
    }

    @Test
    fun `missing pagination fields fall back to a single empty page`() {
        assertEquals(defaultPagination(), Json.decodeFromString<PaginationDto>("{}").toInfo())
        assertEquals(3, defaultPagination(page = 3).page)
    }

    @Test
    fun `exceptions carry a readable message`() {
        assertNull(AppException.Network().message)
        assertEquals("Server error (502)", AppException.Server(502).message)
        assertEquals("Down", AppException.Server(503, ApiError(message = "Down")).message)
        assertEquals("Unauthorized", AppException.Unauthorized().message)
        assertEquals("Forbidden", AppException.Forbidden().message)
        assertEquals("Not found", AppException.NotFound().message)
        assertEquals("Failed to parse response", AppException.Parsing().message)
        assertEquals("Something went wrong", AppException.Unknown().message)
    }

    @Test
    fun `an http error is mapped by status without reading the body`() = runTest {
        val client = HttpClient(MockEngine { respond("", HttpStatusCode.BadGateway) }) { expectSuccess = true }
        val thrown = runCatching { client.get("https://x") }.exceptionOrNull()

        val mapped = ErrorMapper.fromThrowable(assertIs<ResponseException>(thrown))

        assertEquals(502, assertIs<AppException.Server>(mapped).statusCode)
        assertNull(mapped.apiError)
    }
}
