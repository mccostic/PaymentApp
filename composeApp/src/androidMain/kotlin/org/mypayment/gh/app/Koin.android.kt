package org.mypayment.gh.app

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.mypayment.gh.core.network.DataStoreTokenStore
import com.mypayment.gh.core.network.DataStoreUserStore
import com.mypayment.gh.core.network.TokenStore
import com.mypayment.gh.core.network.UserStore
import okio.Path.Companion.toPath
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
        modules(dataStoreModule(appContext))
        modules(appModule)
    }
}

fun dataStoreModule(context: Context) = module {
    single<TokenStore> {
        DataStoreTokenStore(
            PreferenceDataStoreFactory.createWithPath {
                context.filesDir.resolve("token_store.preferences_pb").absolutePath.toPath()
            }
        )
    }
    single<UserStore> {
        DataStoreUserStore(
            PreferenceDataStoreFactory.createWithPath {
                context.filesDir.resolve("user_store.preferences_pb").absolutePath.toPath()
            }
        )
    }
}

fun shareModule(context: Context) = module {
    single<ClipboardManager> { ClipboardManager(context) }
    single<ShareManager> { ShareManager(context) }
    single<FileManager> { FileManager(context) }
}

