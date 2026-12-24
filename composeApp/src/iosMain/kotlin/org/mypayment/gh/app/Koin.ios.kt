package org.mypayment.gh.app

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.mypayment.gh.core.network.DataStoreTokenStore
import com.mypayment.gh.core.network.DataStoreUserStore
import com.mypayment.gh.core.network.TokenStore
import com.mypayment.gh.core.network.UserStore
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.mypayment.gh.app.di.appModule
import org.mypayment.gh.feature.share.platform.ClipboardManager
import org.mypayment.gh.feature.share.platform.FileManager
import org.mypayment.gh.feature.share.platform.ShareManager
import platform.Foundation.NSFileManager
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSUserDomainMask

fun initKoin() {
    startKoin {
        modules(m + iosDataStoreModule() + appModule)
    }
}

fun iosDataStoreModule() = module {
    single<TokenStore> {
        DataStoreTokenStore(
            PreferenceDataStoreFactory.createWithPath {
                iosDocumentPath("token_store.preferences_pb").toPath()
            }
        )
    }
    single<UserStore> {
        DataStoreUserStore(
            PreferenceDataStoreFactory.createWithPath {
                iosDocumentPath("user_store.preferences_pb").toPath()
            }
        )
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun iosDocumentPath(fileName: String): String {
    val docDir = NSFileManager.defaultManager.URLForDirectory(
        NSDocumentDirectory, NSUserDomainMask, null, true, null
    )!!
    return "${docDir.path}/$fileName"
}

val m = module {
    single<ClipboardManager> { ClipboardManager() }
    single<ShareManager> { ShareManager() }
    single<FileManager> { FileManager() }
}
