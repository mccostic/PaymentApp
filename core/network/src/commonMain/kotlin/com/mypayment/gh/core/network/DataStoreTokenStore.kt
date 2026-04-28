package com.mypayment.gh.core.network

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class DataStoreTokenStore(private val dataStore: DataStore<Preferences>) : TokenStore {

    private val ACCESS = stringPreferencesKey("token_access")
    private val REFRESH = stringPreferencesKey("token_refresh")

    private var cachedAccess: String? = null

    override suspend fun getAccess(): String? {
        val prefs = dataStore.data.first()
        val access = prefs[ACCESS]
        cachedAccess = access
        return access
    }

    override suspend fun getRefresh(): String? = dataStore.data.first()[REFRESH]

    override suspend fun set(access: String?, refresh: String?) {
        cachedAccess = access
        dataStore.edit { prefs ->
            if (access != null) prefs[ACCESS] = access else prefs.remove(ACCESS)
            if (refresh != null) prefs[REFRESH] = refresh else prefs.remove(REFRESH)
        }
    }

    override fun isAuthenticated(): Boolean {
        if (cachedAccess?.isNotBlank() == true) return true
        val stored = runBlocking { dataStore.data.first()[ACCESS] }
        cachedAccess = stored
        return stored?.isNotBlank() == true
    }
}
