package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MushafThemeMode
import com.example.data.model.ReadingMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_prefs")

data class UserPreferences(
  val fontSizeSp: Float = 26f,
  val themeMode: MushafThemeMode = MushafThemeMode.PARCHMENT,
  val readingMode: ReadingMode = ReadingMode.VERSE_BY_VERSE,
  val selectedReciterId: String = "ar.alafasy",
  val lastReadSurah: Int = 1,
  val lastReadAyah: Int = 1,
)

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val READING_MODE = stringPreferencesKey("reading_mode")
    val RECITER_ID = stringPreferencesKey("reciter_id")
    val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
    val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
  }

  val preferences: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      val themeName = prefs[Keys.THEME_MODE] ?: MushafThemeMode.PARCHMENT.name
      val readingName = prefs[Keys.READING_MODE] ?: ReadingMode.VERSE_BY_VERSE.name
      UserPreferences(
        fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 26f).coerceIn(18f, 40f),
        themeMode =
          MushafThemeMode.entries.firstOrNull { it.name == themeName }
            ?: MushafThemeMode.PARCHMENT,
        readingMode =
          ReadingMode.entries.firstOrNull { it.name == readingName } ?: ReadingMode.VERSE_BY_VERSE,
        selectedReciterId = prefs[Keys.RECITER_ID] ?: "ar.alafasy",
        lastReadSurah = (prefs[Keys.LAST_READ_SURAH] ?: 1).coerceIn(1, 114),
        lastReadAyah = (prefs[Keys.LAST_READ_AYAH] ?: 1).coerceAtLeast(1),
      )
    }

  suspend fun setFontSize(sizeSp: Float) {
    context.dataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(18f, 40f) }
  }

  suspend fun setThemeMode(mode: MushafThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setReadingMode(mode: ReadingMode) {
    context.dataStore.edit { it[Keys.READING_MODE] = mode.name }
  }

  suspend fun setSelectedReciter(reciterId: String) {
    context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
  }

  suspend fun updateLastRead(surahNumber: Int, ayahNumber: Int) {
    context.dataStore.edit {
      it[Keys.LAST_READ_SURAH] = surahNumber.coerceIn(1, 114)
      it[Keys.LAST_READ_AYAH] = ayahNumber.coerceAtLeast(1)
    }
  }
}
