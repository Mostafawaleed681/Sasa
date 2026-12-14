package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.QuranAudioPlayer
import com.example.data.local.SurahCatalog
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.Ayah
import com.example.data.model.SurahInfo
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ReaderUiState {
  data object Loading : ReaderUiState

  data class Success(val surah: SurahInfo, val ayahs: List<Ayah>) : ReaderUiState

  data class Error(val message: String) : ReaderUiState
}

class SurahReaderViewModel(
  private val surahNumber: Int,
  private val initialAyah: Int,
  private val repository: QuranRepository,
  private val preferencesRepository: UserPreferencesRepository,
  private val audioPlayer: QuranAudioPlayer,
) : ViewModel() {

  private val surahInfo: SurahInfo = SurahCatalog.findSurah(surahNumber)

  private val _uiState = MutableStateFlow<ReaderUiState>(ReaderUiState.Loading)
  val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

  val bookmarkedAyahs: StateFlow<Set<Int>> =
    repository.observeBookmarkedAyahNumbers(surahNumber).stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptySet(),
    )

  private val _selectedAyahForDetails = MutableStateFlow<Ayah?>(null)
  val selectedAyahForDetails: StateFlow<Ayah?> = _selectedAyahForDetails.asStateFlow()

  init {
    observeCachedAyahs()
    loadSurah(forceRefresh = false)
    viewModelScope.launch {
      repository.markSurahVisited(surahNumber)
      preferencesRepository.updateLastRead(surahNumber, initialAyah.coerceAtLeast(1))
    }
  }

  private fun observeCachedAyahs() {
    viewModelScope.launch {
      repository.observeAyahsForSurah(surahNumber).collect { ayahs ->
        if (ayahs.isNotEmpty()) {
          _uiState.value = ReaderUiState.Success(surahInfo, ayahs)
        }
      }
    }
  }

  fun loadSurah(forceRefresh: Boolean) {
    viewModelScope.launch {
      if (_uiState.value !is ReaderUiState.Success) {
        _uiState.value = ReaderUiState.Loading
      }
      val result = repository.ensureSurahLoaded(surahNumber, forceRefresh = forceRefresh)
      if (result.isFailure && _uiState.value !is ReaderUiState.Success) {
        _uiState.value =
          ReaderUiState.Error(
            "تعذر تحميل سورة ${surahInfo.arabicName}. تحقق من اتصالك بالإنترنت ثم حاول مرة أخرى."
          )
      }
    }
  }

  fun selectAyahDetails(ayah: Ayah?) {
    _selectedAyahForDetails.value = ayah
  }

  fun toggleBookmark(ayah: Ayah) {
    viewModelScope.launch {
      val currentlyBookmarked = bookmarkedAyahs.value.contains(ayah.numberInSurah)
      repository.setBookmark(ayah, !currentlyBookmarked)
    }
  }

  fun saveLastReadAyah(ayahNumber: Int) {
    viewModelScope.launch { preferencesRepository.updateLastRead(surahNumber, ayahNumber) }
  }

  fun playFromAyah(ayahNumber: Int) {
    val currentState = _uiState.value as? ReaderUiState.Success ?: return
    viewModelScope.launch {
      val reciterId = preferencesRepository.preferences.first().selectedReciterId
      audioPlayer.playAyah(currentState.ayahs, ayahNumber, reciterId)
    }
  }

  class Factory(
    private val surahNumber: Int,
    private val initialAyah: Int,
    private val repository: QuranRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val audioPlayer: QuranAudioPlayer,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return SurahReaderViewModel(
        surahNumber = surahNumber,
        initialAyah = initialAyah,
        repository = repository,
        preferencesRepository = preferencesRepository,
        audioPlayer = audioPlayer,
      )
        as T
    }
  }
}
