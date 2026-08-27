package com.sepfol.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sepfol_settings")

class AppPreferencesRepository(private val context: Context) {

    private val dataStore = context.dataStore

    companion object {
        val KEY_ACTIVE_WORKSPACE = stringPreferencesKey("active_workspace")
        val KEY_CURRENT_THEME = stringPreferencesKey("current_theme")
        val KEY_LIQUID_GLASS_COLOR = stringPreferencesKey("liquid_glass_color")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
    }

    val activeWorkspace: Flow<WorkspaceType> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val name = preferences[KEY_ACTIVE_WORKSPACE] ?: WorkspaceType.FILES.name
            try {
                WorkspaceType.valueOf(name)
            } catch (e: IllegalArgumentException) {
                WorkspaceType.FILES
            }
        }
        .flowOn(Dispatchers.IO)

    val currentTheme: Flow<SepFolTheme> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val name = preferences[KEY_CURRENT_THEME] ?: SepFolTheme.INDIGO.name
            try {
                SepFolTheme.valueOf(name)
            } catch (e: IllegalArgumentException) {
                SepFolTheme.INDIGO
            }
        }
        .flowOn(Dispatchers.IO)

    val liquidGlassColor: Flow<LiquidColor> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val name = preferences[KEY_LIQUID_GLASS_COLOR] ?: LiquidColor.VIOLET.name
            try {
                LiquidColor.valueOf(name)
            } catch (e: IllegalArgumentException) {
                LiquidColor.VIOLET
            }
        }
        .flowOn(Dispatchers.IO)

    val themeMode: Flow<ThemeMode> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val name = preferences[KEY_THEME_MODE] ?: ThemeMode.DARK.name
            try {
                ThemeMode.valueOf(name)
            } catch (e: IllegalArgumentException) {
                ThemeMode.DARK
            }
        }
        .flowOn(Dispatchers.IO)

    val geminiApiKey: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_GEMINI_API_KEY] ?: ""
        }
        .flowOn(Dispatchers.IO)

    suspend fun setActiveWorkspace(workspace: WorkspaceType) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[KEY_ACTIVE_WORKSPACE] = workspace.name
            }
        }
    }

    suspend fun setCurrentTheme(theme: SepFolTheme) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[KEY_CURRENT_THEME] = theme.name
            }
        }
    }

    suspend fun setLiquidGlassColor(color: LiquidColor) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[KEY_LIQUID_GLASS_COLOR] = color.name
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[KEY_THEME_MODE] = mode.name
            }
        }
    }

    suspend fun setGeminiApiKey(apiKey: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { preferences ->
                preferences[KEY_GEMINI_API_KEY] = apiKey.trim()
            }
        }
    }
}
