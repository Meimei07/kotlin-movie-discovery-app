package com.example.moviediscovery

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(
    name = "auth_preferences"
)

class TokenManager(context: Context) {
    private val context = context.applicationContext

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("access_token")
    }

    // Save token
    suspend fun saveToken(token: String) = context.dataStore.edit { it[TOKEN_KEY] = token }

    // Get token
    suspend fun getToken(): String? = context.dataStore.data.first()[TOKEN_KEY]

    // Delete token (logout)
    suspend fun clearToken() = context.dataStore.edit { it.remove(TOKEN_KEY) }
}