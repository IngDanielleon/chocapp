package com.unab.chocapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chocapp_prefs")

/** Persiste y recupera el token Bearer de la sesión actual usando DataStore. */
interface TokenStore {
    suspend fun save(token: String)
    suspend fun getToken(): String?
    suspend fun clear()
    suspend fun getUserId(): String?
    suspend fun saveUserId(userId: String)
}

class TokenStoreImpl(private val context: Context) : TokenStore {

    private companion object {
        val KEY_TOKEN   = stringPreferencesKey("auth_token")
        val KEY_USER_ID = stringPreferencesKey("user_id")
    }

    override suspend fun save(token: String) {
        context.dataStore.edit { it[KEY_TOKEN] = token }
    }

    override suspend fun getToken(): String? =
        context.dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_TOKEN] }
            .firstOrNull()

    override suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }

    override suspend fun getUserId(): String? =
        context.dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_USER_ID] }
            .firstOrNull()

    override suspend fun saveUserId(userId: String) {
        context.dataStore.edit { it[KEY_USER_ID] = userId }
    }
}
