package com.mypayment.gh.core.network

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.concurrent.Volatile

class DataStoreTokenStore(private val dataStore: DataStore<Preferences>) : TokenStore {

    private val ACCESS = stringPreferencesKey("token_access")
    private val REFRESH = stringPreferencesKey("token_refresh")

    @Volatile
    private var cacheLoaded = false
    @Volatile private var cachedAccess: String? = null
    @Volatile private var cachedRefresh: String? = null

    private suspend fun ensureLoaded() {
        if (cacheLoaded) return
        val prefs = dataStore.data.first()
        cachedAccess = prefs[ACCESS]
        cachedRefresh = prefs[REFRESH]
        cacheLoaded = true
    }

    override suspend fun getAccess(): String? {
        ensureLoaded()
        return cachedAccess
    }

    override suspend fun getRefresh(): String? {
        ensureLoaded()
        return cachedRefresh
    }

    override suspend fun set(access: String?, refresh: String?) {
        cachedAccess = access
        cachedRefresh = refresh
        cacheLoaded = true
        dataStore.edit { prefs ->
            if (access != null) prefs[ACCESS] = access else prefs.remove(ACCESS)
            if (refresh != null) prefs[REFRESH] = refresh else prefs.remove(REFRESH)
        }
    }

    override fun isAuthenticated(): Boolean {
        if (cacheLoaded) return cachedAccess?.isNotBlank() == true
        val prefs = runBlocking { dataStore.data.first() }
        cachedAccess = prefs[ACCESS]
        cachedRefresh = prefs[REFRESH]
        cacheLoaded = true
        return cachedAccess?.isNotBlank() == true
    }
}
