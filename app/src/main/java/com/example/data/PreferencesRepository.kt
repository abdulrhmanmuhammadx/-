package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore(name = "solidstate2_prefs")

class PreferencesRepository(private val context: Context) {
    private val uiSoundKey = booleanPreferencesKey("ui_sound_enabled")
    private val localAvatarPathKey = stringPreferencesKey("local_avatar_path")

    val uiSoundEnabled: Flow<Boolean> = context.appDataStore.data.map { prefs ->
        prefs[uiSoundKey] ?: true
    }

    val localAvatarUri: Flow<String?> = context.appDataStore.data.map { prefs ->
        prefs[localAvatarPathKey]
    }

    suspend fun setUiSoundEnabled(enabled: Boolean) {
        context.appDataStore.edit { prefs ->
            prefs[uiSoundKey] = enabled
        }
    }

    suspend fun setLocalAvatarUri(uri: String?) {
        context.appDataStore.edit { prefs ->
            if (uri.isNullOrBlank()) prefs.remove(localAvatarPathKey)
            else prefs[localAvatarPathKey] = uri
        }
    }
}
