package com.mypayment.gh.core.network

import io.ktor.client.engine.HttpClientEngineFactory

import io.ktor.client.engine.okhttp.*

actual fun engine(): HttpClientEngineFactory<*> = OkHttp