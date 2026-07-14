package com.taskmaster.app.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "session")

class SessionManager(private val context: Context) {

    companion object {
        val USER_ID = intPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val FULL_NAME = stringPreferencesKey("full_name")
    }

    val userId: Flow<Int> = context.dataStore.data.map { it[USER_ID] ?: -1 }
    val username: Flow<String> = context.dataStore.data.map { it[USERNAME] ?: "" }
    val fullName: Flow<String> = context.dataStore.data.map { it[FULL_NAME] ?: "" }

    suspend fun saveSession(userId: Int, username: String, fullName: String = "") {
        context.dataStore.edit {
            it[USER_ID] = userId
            it[USERNAME] = username
            it[FULL_NAME] = fullName
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}