package org.mypayment.gh.app

import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.mypayment.gh.app.di.appModule
import org.mypayment.gh.feature.share.platform.ClipboardManager
import org.mypayment.gh.feature.share.platform.FileManager
import org.mypayment.gh.feature.share.platform.ShareManager


fun initKoin() {
    startKoin {
        modules(m+appModule)
    }
}
val m = module {
    single<ClipboardManager> { ClipboardManager() }
    single<ShareManager> { ShareManager() }
    single<FileManager> { FileManager() }
}
