package com.mypayment.gh.core.network

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class DataStoreUserStore(private val dataStore: DataStore<Preferences>) : UserStore {

    private val PHONE = stringPreferencesKey("user_phone")
    private val FIRST_NAME = stringPreferencesKey("user_first_name")
    private val LAST_NAME = stringPreferencesKey("user_last_name")

    private val scope = CoroutineScope(Dispatchers.IO)

    private var phone: String? = null
    private var firstName: String? = null
    private var lastName: String? = null

    override fun save(phone: String?, firstName: String?, lastName: String?) {
        this.phone = phone
        this.firstName = firstName
        this.lastName = lastName
        scope.launch {
            dataStore.edit { prefs ->
                if (phone != null) prefs[PHONE] = phone else prefs.remove(PHONE)
                if (firstName != null) prefs[FIRST_NAME] = firstName else prefs.remove(FIRST_NAME)
                if (lastName != null) prefs[LAST_NAME] = lastName else prefs.remove(LAST_NAME)
            }
        }
    }

    override fun getPhone(): String? =
        phone ?: runBlocking { dataStore.data.first()[PHONE] }.also { phone = it }

    override fun getFirstName(): String? =
        firstName ?: runBlocking { dataStore.data.first()[FIRST_NAME] }.also { firstName = it }

    override fun getLastName(): String? =
        lastName ?: runBlocking { dataStore.data.first()[LAST_NAME] }.also { lastName = it }

    override fun clear() {
        phone = null
        firstName = null
        lastName = null
        scope.launch { dataStore.edit { it.clear() } }
    }
}
