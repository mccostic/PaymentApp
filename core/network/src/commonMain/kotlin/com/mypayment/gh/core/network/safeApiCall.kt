package com.mypayment.gh.core.network

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

suspend inline fun <T> safeApiCall(
    dispatcher: CoroutineDispatcher,
    crossinline block: suspend () -> T
): ApiResult<T> = withContext(dispatcher) {
    try {
        ApiResult.Success(block())
    } catch (t: Throwable) {
        println("**********************************************  safeApiCall:${t.message}")
        val mapped: AppException = ErrorMapper.fromThrowableWithBody(t)
        ApiResult.Error(mapped)
    }
}