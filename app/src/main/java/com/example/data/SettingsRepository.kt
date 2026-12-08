package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.ServerSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.pilampDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pilamp_settings",
)

class SettingsRepository(private val context: Context) {

    val settingsFlow: Flow<ServerSettings> = context.pilampDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val host = prefs[KEY_HOST]?.takeIf { it.isNotBlank() } ?: ServerSettings.DEFAULT_HOST
            val port = prefs[KEY_PORT]?.takeIf { it in 1..65535 } ?: ServerSettings.DEFAULT_PORT
            val langName = prefs[KEY_LANGUAGE] ?: AppLanguage.PERSIAN.name
            val language = runCatching { AppLanguage.valueOf(langName) }
                .getOrDefault(AppLanguage.PERSIAN)
            ServerSettings(host = host, port = port, language = language)
        }

    suspend fun saveServerEndpoint(host: String, port: Int) {
        val sanitizedHost = sanitizeHost(host)
        val validPort = port.coerceIn(1, 65535)
        context.pilampDataStore.edit { prefs ->
            prefs[KEY_HOST] = sanitizedHost
            prefs[KEY_PORT] = validPort
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.pilampDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.name
        }
    }

    companion object {
        private val KEY_HOST = stringPreferencesKey("raspberry_pi_host")
        private val KEY_PORT = intPreferencesKey("raspberry_pi_port")
        private val KEY_LANGUAGE = stringPreferencesKey("app_language")

        fun sanitizeHost(raw: String): String {
            return raw.trim()
                .removePrefix("ws://")
                .removePrefix("wss://")
                .removePrefix("http://")
                .removePrefix("https://")
                .substringBefore("/")
                .substringBefore(":")
                .ifBlank { ServerSettings.DEFAULT_HOST }
        }
    }
}
