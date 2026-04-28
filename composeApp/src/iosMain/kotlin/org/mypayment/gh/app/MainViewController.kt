package org.mypayment.gh.app

import androidx.compose.ui.window.ComposeUIViewController
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.ktor3.KtorNetworkFetcherFactory

fun MainViewController() = ComposeUIViewController {
    SingletonImageLoader.setSafe {
        ImageLoader.Builder(it)
            .components { add(KtorNetworkFetcherFactory()) }
            .build()
    }
    initKoin()
    App()
}