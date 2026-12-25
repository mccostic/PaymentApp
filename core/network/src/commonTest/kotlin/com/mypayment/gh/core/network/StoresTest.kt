package com.mypayment.gh.core.network

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class MemoryDataStore : DataStore<Preferences> {
    override val data = MutableStateFlow(emptyPreferences())
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(data.value).also { data.value = it }
}

class StoresTest {

    private val disk = MemoryDataStore()
    private val phoneKey = stringPreferencesKey("user_phone")

    /** The user store writes in the background. */
    private suspend fun awaitDisk(predicate: (Preferences) -> Boolean) = disk.data.first(predicate)

    @Test
    fun `tokens are saved read back and removed`() = runTest {
        DataStoreTokenStore(disk).set("a", "r")

        val restarted = DataStoreTokenStore(disk)
        assertEquals("a", restarted.getAccess())
        assertEquals("r", restarted.getRefresh())
        assertTrue(restarted.isAuthenticated())

        restarted.set(null, null)
        assertNull(restarted.getAccess())
        assertFalse(DataStoreTokenStore(disk).isAuthenticated())
    }

    @Test
    fun `authentication is known before anything has been read`() = runTest {
        DataStoreTokenStore(disk).set("a", null)

        val restarted = DataStoreTokenStore(disk)
        assertTrue(restarted.isAuthenticated())
        assertNull(restarted.getRefresh())
    }

    @Test
    fun `user is saved read back and cleared`() = runTest {
        val store = DataStoreUserStore(disk)
        store.save("+1", "Ama", "Mensah")
        awaitDisk { it[phoneKey] == "+1" }

        val restarted = DataStoreUserStore(disk)
        repeat(2) {
            assertEquals("+1", restarted.getPhone())
            assertEquals("Ama", restarted.getFirstName())
            assertEquals("Mensah", restarted.getLastName())
        }

        restarted.save(null, null, null)
        awaitDisk { it[phoneKey] == null }

        store.save("+2", null, null)
        awaitDisk { it[phoneKey] == "+2" }
        store.clear()
        awaitDisk { it.asMap().isEmpty() }
        assertNull(store.getPhone())
        assertNull(store.getFirstName())
        assertNull(store.getLastName())
    }

    @Test
    fun `in memory stores hold their values`() = runTest {
        val tokens = InMemoryTokenStore()
        assertFalse(tokens.isAuthenticated())
        val repository = TokenRepositoryImpl(tokens)
        repository.save("a", "r")
        assertEquals("a", repository.access())
        assertEquals("r", repository.refresh())
        assertTrue(repository.isAuthenticated())
        repository.clear()
        assertNull(repository.access())

        val users = InMemoryUserStore()
        users.save("+1", "Ama", "Mensah")
        assertEquals(listOf("+1", "Ama", "Mensah"), listOf(users.getPhone(), users.getFirstName(), users.getLastName()))
        users.clear()
        assertNull(users.getPhone())
    }
}
