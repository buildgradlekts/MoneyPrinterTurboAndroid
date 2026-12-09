package com.moneyprinterturbo.storage.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Preferencias persistentes de la aplicación (DataStore).
 * Fase 2 expone el mecanismo; las preferencias de producto se irán registrando
 * sin romper la API existente.
 */
class AppPreferences(context: Context) {
    private val dataStore = PreferenceDataStoreFactory.create(
        scope = context,
        produceFile = { context.preferencesDataStoreFile(DATASTORE_NAME) },
    )

    val themeDark: Flow<Boolean> =
        dataStore.data.map { preferences ->
            preferences[KEY_THEME_DARK] ?: false
        }

    suspend fun setThemeDark(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_DARK] = value
        }
    }

    companion object {
        private const val DATASTORE_NAME = "mpt_preferences"
        private val KEY_THEME_DARK = booleanPreferencesKey("theme_dark")
    }
}
