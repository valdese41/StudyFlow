package com.example.studyflow.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

class SessionManager(context: Context) {
    private val dataStore = context.dataStore
    
    companion object {
        val USERNAME_KEY = stringPreferencesKey("username")
        val PASSWORD_KEY = stringPreferencesKey("password")
        val IS_LOGGED_IN_KEY = stringPreferencesKey("is_logged_in")
    }
    
    val usernameFlow: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USERNAME_KEY]
    }
    
    val isLoggedInFlow: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN_KEY] == "true"
    }
    
    suspend fun saveSession(username: String, password: String) {
        dataStore.edit { preferences ->
            preferences[USERNAME_KEY] = username
            preferences[PASSWORD_KEY] = password
            preferences[IS_LOGGED_IN_KEY] = "true"
        }
    }
    
    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(USERNAME_KEY)
            preferences.remove(PASSWORD_KEY)
            preferences[IS_LOGGED_IN_KEY] = "false"
        }
    }
    
    suspend fun getUsername(): String? {
        return dataStore.data.first()[USERNAME_KEY]
    }
    
    suspend fun getPassword(): String? {
        return dataStore.data.first()[PASSWORD_KEY]
    }
}

