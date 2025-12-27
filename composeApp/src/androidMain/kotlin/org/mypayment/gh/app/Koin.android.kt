package org.mypayment.gh.app

import android.content.Context
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.mypayment.gh.app.di.appModule
import org.mypayment.gh.feature.share.platform.ClipboardManager
import org.mypayment.gh.feature.share.platform.FileManager
import org.mypayment.gh.feature.share.platform.ShareManager

fun initKoin(appContext: Context, config: KoinAppDeclaration? = null) {
    startKoin {
        androidLogger(Level.DEBUG)
        config?.invoke(this)
        modules(shareModule(appContext))
        modules(appModule)

    }
}

fun shareModule(context: Context) = module {
    single<ClipboardManager> { ClipboardManager(context) }
    single<ShareManager> { ShareManager(context) }
    single<FileManager> { FileManager(context) }
}

