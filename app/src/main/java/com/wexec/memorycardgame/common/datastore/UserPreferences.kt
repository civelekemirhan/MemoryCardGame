package com.wexec.memorycardgame.common.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {
    companion object {
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_AVATAR = intPreferencesKey("user_avatar")
        private val IS_FIRST_TIME = stringPreferencesKey("is_first_time")
        private val SOUND_ENABLED = stringPreferencesKey("sound_enabled")
    }

    val userName: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_NAME]
    }

    val userAvatar: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[USER_AVATAR] ?: 0
    }

    val isFirstTime: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_FIRST_TIME] != "false"
    }

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SOUND_ENABLED] != "false"
    }

    suspend fun saveUserData(name: String, avatarIndex: Int) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME] = name
            prefs[USER_AVATAR] = avatarIndex
            prefs[IS_FIRST_TIME] = "false"
        }
    }

    suspend fun toggleSound(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[SOUND_ENABLED] = if (enabled) "true" else "false"
        }
    }
}