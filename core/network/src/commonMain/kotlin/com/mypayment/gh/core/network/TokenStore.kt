package com.mypayment.gh.core.network

interface TokenStore {
    suspend fun getAccess(): String?
    suspend fun getRefresh(): String?
    suspend fun set(access: String?, refresh: String?)
    fun isAuthenticated(): Boolean
}

class InMemoryTokenStore : TokenStore {
    private var a: String? = null
    private var r: String? = null
    override suspend fun getAccess() = a
    override suspend fun getRefresh() = r
    override suspend fun set(access: String?, refresh: String?) { a = access; r = refresh }
    override fun isAuthenticated(): Boolean {
        return a?.isNotBlank() == true
    }
}


interface TokenRepository {
    suspend fun access(): String?
    suspend fun refresh(): String?
    suspend fun save(access: String?, refresh: String?)
    suspend fun clear()
    fun isAuthenticated(): Boolean
}

class TokenRepositoryImpl(private val store: TokenStore) : TokenRepository {
    override suspend fun access() = store.getAccess()
    override suspend fun refresh() = store.getRefresh()
    override suspend fun save(access: String?, refresh: String?) = store.set(access = access, refresh=refresh)
    override suspend fun clear() = store.set(null, null)
    override fun isAuthenticated() = store.isAuthenticated()
}