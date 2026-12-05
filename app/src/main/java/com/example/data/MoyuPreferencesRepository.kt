package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.moyuDataStore: DataStore<Preferences> by preferencesDataStore(name = "moyu_prefs")

data class MoyuPreferences(
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val woodfishPhraseIndex: Int = 0,
)

class MoyuPreferencesRepository(private val context: Context) {
  private object Keys {
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val WOODFISH_PHRASE_INDEX = intPreferencesKey("woodfish_phrase_index")
  }

  val preferencesFlow: Flow<MoyuPreferences> =
    context.moyuDataStore.data.map { prefs ->
      val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
      val mode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM
      MoyuPreferences(
        soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        themeMode = mode,
        woodfishPhraseIndex = prefs[Keys.WOODFISH_PHRASE_INDEX] ?: 0,
      )
    }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.moyuDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.moyuDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.moyuDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setWoodfishPhraseIndex(index: Int) {
    context.moyuDataStore.edit { it[Keys.WOODFISH_PHRASE_INDEX] = index }
  }
}
