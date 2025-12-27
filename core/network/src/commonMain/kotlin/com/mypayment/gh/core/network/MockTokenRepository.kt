package com.mypayment.gh.core.network

/*class MockTokenRepository : TokenRepository {
    private val storage = mutableMapOf<String, String>()

    override fun save(key: String, value: String) {
        storage[key] = value
        println("🔑 MOCK TokenRepository: Saved '$key' = '$value'")
    }

    override fun get(key: String): String? {
        val value = storage[key]
        println("🔑 MOCK TokenRepository: Retrieved '$key' = '$value'")
        return value
    }

    override fun remove(key: String) {
        storage.remove(key)
        println("🔑 MOCK TokenRepository: Removed '$key'")
    }

    override suspend fun access(): String? {
        TODO("Not yet implemented")
    }

    override suspend fun refresh(): String? {
        TODO("Not yet implemented")
    }

    override suspend fun save(access: String?, refresh: String?) {
        storage[key] = value
        println("🔑 MOCK TokenRepository: Saved '$key' = '$value'")
    }

    override fun clear() {
        storage.clear()
        println("🔑 MOCK TokenRepository: Cleared all tokens")
    }

    override fun isAuthenticated(): Boolean {
        TODO("Not yet implemented")
    }
}*/
