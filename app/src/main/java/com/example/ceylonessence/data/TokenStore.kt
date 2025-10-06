package com.example.ceylonessence.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("auth_store")
private object Keys { val TOKEN = stringPreferencesKey("token") }

class TokenStore(private val context: Context) {
    suspend fun get(): String? = context.ds.data.map { it[Keys.TOKEN] }.first()
    suspend fun save(token: String) { context.ds.edit { it[Keys.TOKEN] = token } }
    suspend fun clear() { context.ds.edit { it.remove(Keys.TOKEN) } }
}
