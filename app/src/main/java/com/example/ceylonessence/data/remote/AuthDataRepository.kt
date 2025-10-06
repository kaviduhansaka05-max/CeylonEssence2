package com.example.ceylonessence.data.remote

import com.example.ceylonessence.data.*

class AuthDataRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    private var tokenCache: String? = null
    fun currentToken(): String? = tokenCache

    suspend fun initFromStore() {
        tokenCache = tokenStore.get() // read from local storage
    }

    suspend fun login(email: String, password: String): User {
        val res = api.login(LoginReq(email, password))
        tokenCache = res.token
        tokenStore.save(res.token) // write to the local storage
        return res.user
    }

    suspend fun register(name: String, email: String, password: String): User {
        val res = api.register(RegisterReq(name, email, password, password))
        tokenCache = res.token
        tokenStore.save(res.token)
        return res.user
    }

    suspend fun me(): User = api.me()

    suspend fun logout() {
        runCatching { api.logout() }
        tokenCache = null
        tokenStore.clear()
    }
}
