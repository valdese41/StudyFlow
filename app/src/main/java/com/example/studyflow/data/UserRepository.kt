package com.example.studyflow.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.userDataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> by preferencesDataStore(name = "users")

class UserRepository(context: Context) {
    private val dataStore = context.userDataStore
    
    companion object {
        private fun userKey(username: String) = stringPreferencesKey("user_$username")
    }
    
    sealed class AuthResult {
        data class Success(val message: String? = null) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }
    
    suspend fun createUser(username: String, password: String): AuthResult {
        return try {
            val existing = dataStore.data.first()[userKey(username)]
            if (existing != null) {
                AuthResult.Error("El usuario ya existe")
            } else {
                dataStore.edit { preferences ->
                    preferences[userKey(username)] = password
                }
                AuthResult.Success()
            }
        } catch (e: Exception) {
            AuthResult.Error("Error al crear el usuario: ${e.message}")
        }
    }
    
    suspend fun verifyUser(username: String, password: String): AuthResult {
        return try {
            val storedPassword = dataStore.data.first()[userKey(username)]
            if (storedPassword == null) {
                AuthResult.Error("Usuario no encontrado")
            } else if (storedPassword != password) {
                AuthResult.Error("Contraseña incorrecta")
            } else {
                AuthResult.Success()
            }
        } catch (e: Exception) {
            AuthResult.Error("Error al verificar credenciales: ${e.message}")
        }
    }
    
    suspend fun updatePassword(username: String, oldPassword: String, newPassword: String): AuthResult {
        return try {
            val storedPassword = dataStore.data.first()[userKey(username)]
            if (storedPassword == null) {
                AuthResult.Error("Usuario no encontrado")
            } else if (storedPassword != oldPassword) {
                AuthResult.Error("La contraseña actual es incorrecta")
            } else {
                dataStore.edit { preferences ->
                    preferences[userKey(username)] = newPassword
                }
                AuthResult.Success("Contraseña actualizada exitosamente")
            }
        } catch (e: Exception) {
            AuthResult.Error("Error al actualizar contraseña: ${e.message}")
        }
    }
}

