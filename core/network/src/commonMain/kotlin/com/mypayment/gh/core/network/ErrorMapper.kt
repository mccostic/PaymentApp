package com.mypayment.gh.core.network

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

object ErrorMapper {

    /**
     * NON-SUSPEND mapper:
     * - Safe to use from places like CoroutineExceptionHandler.
     * - Does NOT read/parse the response body (so no business mapping).
     * - Still buckets into generic AppException types.
     */
    fun fromThrowable(t: Throwable): AppException = when (t) {
        is CancellationException         -> throw t
        is RedirectResponseException     -> mapResponseExceptionShallow(t)
        is ClientRequestException        -> mapResponseExceptionShallow(t)
        is ServerResponseException       -> mapResponseExceptionShallow(t)
        is ResponseException             -> mapResponseExceptionShallow(t)
        is HttpRequestTimeoutException   -> AppException.Network("Request timed out", t)
        is ConnectTimeoutException       -> AppException.Network("Connection timed out", t)
        is UnresolvedAddressException    -> AppException.Network("Unable to resolve host", t)
        is SerializationException        -> AppException.Parsing(cause = t)
        else                             -> AppException.Unknown(cause = t)
    }


    /**
     * Same as [fromThrowable], but for HTTP errors also reads the response body so that the
     * backend's own "message" can be shown to the user.
     */
    suspend fun fromThrowableWithBody(t: Throwable): AppException {
        if (t !is ResponseException) return fromThrowable(t)

        val body = try {
            t.response.bodyAsText()
        } catch (c: CancellationException) {
            throw c
        } catch (_: Exception) {
            ""
        }
        return mapResponseException(t, parseErrorMessage(body))
    }

    /** Reads "message" from a body like {"ok":false,"message":"...","meta":[]}. */
    internal fun parseErrorMessage(body: String): String? {
        val json = try {
            Json.parseToJsonElement(body) as? JsonObject
        } catch (_: SerializationException) {
            null
        }
        val message = json?.get("message") as? JsonPrimitive
        return message?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }
    }

    /** Generic mapping without reading body (non-suspending). */
    private fun mapResponseExceptionShallow(e: ResponseException): AppException =
        mapResponseException(e, message = null)

    private fun mapResponseException(e: ResponseException, message: String?): AppException {
        return when (e.response.status) {
            HttpStatusCode.Unauthorized -> AppException.Unauthorized(e, message)
            HttpStatusCode.Forbidden    -> AppException.Forbidden(e, message)
            HttpStatusCode.NotFound     -> AppException.NotFound(e, message)
            else                        -> AppException.Server(
                statusCode = e.response.status.value,
                apiError   = message?.let { ApiError(message = it) },
                cause      = e
            )
        }
    }

}