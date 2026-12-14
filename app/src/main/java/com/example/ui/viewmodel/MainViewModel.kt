package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioPlayer
import com.example.data.local.ArabicTextUtils
import com.example.data.local.BookmarkEntity
import com.example.data.local.SurahCatalog
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.Ayah
import com.example.data.model.MushafThemeMode
import com.example.data.model.ReadingMode
import com.example.data.model.RevelationType
import com.example.data.model.SurahInfo
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SurahFilter(val labelArabic: String) {
  ALL("الكل"),
  MECCAN("مكية"),
  MEDINAN("مدنية"),
  JUZ("الأجزاء"),
}

data class OfflineDownloadState(
  val isDownloading: Boolean = false,
  val completedCount: Int = 0,
  val totalCount: Int = 0,
  val statusMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
  private val repository: QuranRepository,
  private val preferencesRepository: UserPreferencesRepository,
  private val audioPlayer: QuranAudioPlayer,
) : ViewModel() {

  val preferences: StateFlow<UserPreferences> =
    preferencesRepository.preferences.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserPreferences(),
    )

  val cachedSurahNumbers: StateFlow<Set<Int>> =
    repository.observeCachedSurahNumbers().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptySet(),
    )

  val readSurahNumbers: StateFlow<Set<Int>> =
    repository.observeReadSurahNumbers().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptySet(),
    )

  val bookmarks: StateFlow<List<BookmarkEntity>> =
    repository.observeAllBookmarks().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

  private val _surahSearchQuery = MutableStateFlow("")
  val surahSearchQuery: StateFlow<String> = _surahSearchQuery.asStateFlow()

  private val _surahFilter = MutableStateFlow(SurahFilter.ALL)
  val surahFilter: StateFlow<SurahFilter> = _surahFilter.asStateFlow()

  val filteredSurahs: StateFlow<List<SurahInfo>> =
    combine(_surahSearchQuery, _surahFilter) { query, filter ->
        val cleanQuery = ArabicTextUtils.stripTashkeel(query)
        SurahCatalog.allSurahs.filter { surah ->
          val matchesFilter =
            when (filter) {
              SurahFilter.ALL, SurahFilter.JUZ -> true
              SurahFilter.MECCAN -> surah.revelationType == RevelationType.MECCAN
              SurahFilter.MEDINAN -> surah.revelationType == RevelationType.MEDINAN
            }
          val matchesQuery =
            cleanQuery.isBlank() ||
              surah.cleanName.contains(cleanQuery, ignoreCase = true) ||
              surah.arabicName.contains(query.trim(), ignoreCase = true) ||
              surah.number.toString() == cleanQuery
          matchesFilter && matchesQuery
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SurahCatalog.allSurahs,
      )

  private val _ayahSearchQuery = MutableStateFlow("")
  val ayahSearchQuery: StateFlow<String> = _ayahSearchQuery.asStateFlow()

  val ayahSearchResults: StateFlow<List<Ayah>> =
    _ayahSearchQuery
      .flatMapLatest { query ->
        val clean = ArabicTextUtils.stripTashkeel(query)
        if (clean.length < 2) flowOf(emptyList()) else repository.searchCachedAyahs(clean)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  private val _downloadState = MutableStateFlow(OfflineDownloadState())
  val downloadState: StateFlow<OfflineDownloadState> = _downloadState.asStateFlow()

  init {
    viewModelScope.launch { repository.seedBundledStarterSurahsIfNeeded() }
  }

  fun updateSurahSearch(query: String) {
    _surahSearchQuery.value = query
  }

  fun updateSurahFilter(filter: SurahFilter) {
    _surahFilter.value = filter
  }

  fun updateAyahSearch(query: String) {
    _ayahSearchQuery.value = query
  }

  fun setFontSize(sizeSp: Float) {
    viewModelScope.launch { preferencesRepository.setFontSize(sizeSp) }
  }

  fun setThemeMode(mode: MushafThemeMode) {
    viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
  }

  fun setReadingMode(mode: ReadingMode) {
    viewModelScope.launch { preferencesRepository.setReadingMode(mode) }
  }

  fun setSelectedReciter(reciterId: String) {
    viewModelScope.launch {
      preferencesRepository.setSelectedReciter(reciterId)
      audioPlayer.updateReciter(reciterId)
    }
  }

  fun removeBookmark(surahNumber: Int, ayahNumber: Int) {
    viewModelScope.launch { repository.removeBookmark(surahNumber, ayahNumber) }
  }

  fun resetReadProgress() {
    viewModelScope.launch { repository.resetReadProgress() }
  }

  fun downloadSurahBatch(surahNumbers: List<Int>, label: String) {
    if (_downloadState.value.isDownloading) return
    viewModelScope.launch {
      _downloadState.value =
        OfflineDownloadState(
          isDownloading = true,
          completedCount = 0,
          totalCount = surahNumbers.size,
          statusMessage = "جاري تحميل $label...",
        )
      var successCount = 0
      surahNumbers.forEachIndexed { index, surahNum ->
        val result = repository.ensureSurahLoaded(surahNum)
        if (result.isSuccess) successCount++
        _downloadState.update { it.copy(completedCount = index + 1) }
      }
      _downloadState.value =
        OfflineDownloadState(
          isDownloading = false,
          completedCount = successCount,
          totalCount = surahNumbers.size,
          statusMessage =
            if (successCount == surahNumbers.size) {
              "تم تحميل $label بنجاح للقراءة بدون إنترنت."
            } else {
              "تم حفظ $successCount من ${surahNumbers.size} سورة."
            },
        )
    }
  }

  fun togglePlayPause() = audioPlayer.togglePlayPause()

  fun nextAyah() = audioPlayer.nextAyah()

  fun previousAyah() = audioPlayer.previousAyah()

  fun stopAudio() = audioPlayer.stop()

  fun toggleRepeatAyah() = audioPlayer.toggleRepeatAyah()

  fun clearAudioError() = audioPlayer.clearError()

  class Factory(
    private val repository: QuranRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val audioPlayer: QuranAudioPlayer,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MainViewModel(repository, preferencesRepository, audioPlayer) as T
    }
  }
}
