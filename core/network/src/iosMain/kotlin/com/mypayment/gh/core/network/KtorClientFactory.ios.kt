package com.mypayment.gh.core.network

import io.ktor.client.engine.HttpClientEngineFactory

import io.ktor.client.engine.darwin.*

actual fun engine(): HttpClientEngineFactory<*> = Darwin