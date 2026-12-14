package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.Ayah
import com.example.data.model.QuranConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AudioPlaybackState(
  val isPlaying: Boolean = false,
  val isLoading: Boolean = false,
  val currentSurahNumber: Int? = null,
  val currentAyahNumber: Int? = null,
  val currentGlobalAyahNumber: Int? = null,
  val reciterId: String = "ar.alafasy",
  val repeatAyah: Boolean = false,
  val errorMessage: String? = null,
)

class QuranAudioPlayer {
  private var mediaPlayer: MediaPlayer? = null
  private var playlist: List<Ayah> = emptyList()
  private var currentIndex: Int = -1

  private val _state = MutableStateFlow(AudioPlaybackState())
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  fun playAyah(ayahs: List<Ayah>, ayahNumberInSurah: Int, reciterId: String) {
    playlist = ayahs
    val targetIndex = ayahs.indexOfFirst { it.numberInSurah == ayahNumberInSurah }
    if (targetIndex < 0) return

    currentIndex = targetIndex
    _state.update { it.copy(reciterId = reciterId, errorMessage = null) }
    startPlaybackAt(targetIndex, reciterId)
  }

  fun togglePlayPause() {
    val player = mediaPlayer ?: return
    if (_state.value.isLoading) return
    if (player.isPlaying) {
      player.pause()
      _state.update { it.copy(isPlaying = false) }
    } else {
      player.start()
      _state.update { it.copy(isPlaying = true) }
    }
  }

  fun nextAyah() {
    if (playlist.isEmpty() || currentIndex + 1 >= playlist.size) {
      stop()
      return
    }
    currentIndex += 1
    startPlaybackAt(currentIndex, _state.value.reciterId)
  }

  fun previousAyah() {
    if (playlist.isEmpty() || currentIndex - 1 < 0) return
    currentIndex -= 1
    startPlaybackAt(currentIndex, _state.value.reciterId)
  }

  fun toggleRepeatAyah() {
    _state.update { it.copy(repeatAyah = !it.repeatAyah) }
  }

  fun updateReciter(reciterId: String) {
    val wasActive = _state.value.currentSurahNumber != null
    _state.update { it.copy(reciterId = reciterId) }
    if (wasActive && currentIndex in playlist.indices) {
      startPlaybackAt(currentIndex, reciterId)
    }
  }

  fun clearError() {
    _state.update { it.copy(errorMessage = null) }
  }

  fun stop() {
    releasePlayer()
    _state.update {
      it.copy(
        isPlaying = false,
        isLoading = false,
        currentSurahNumber = null,
        currentAyahNumber = null,
        currentGlobalAyahNumber = null,
        errorMessage = null,
      )
    }
  }

  private fun startPlaybackAt(index: Int, reciterId: String) {
    val ayah = playlist.getOrNull(index) ?: return
    val url = QuranConstants.audioUrlForAyah(reciterId, ayah.globalNumber)

    releasePlayer()
    _state.update {
      it.copy(
        isLoading = true,
        isPlaying = false,
        currentSurahNumber = ayah.surahNumber,
        currentAyahNumber = ayah.numberInSurah,
        currentGlobalAyahNumber = ayah.globalNumber,
        reciterId = reciterId,
        errorMessage = null,
      )
    }

    val player =
      MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        )
        setOnPreparedListener { mp ->
          mp.start()
          _state.update { it.copy(isLoading = false, isPlaying = true) }
        }
        setOnCompletionListener {
          if (_state.value.repeatAyah) {
            startPlaybackAt(currentIndex, _state.value.reciterId)
          } else if (currentIndex + 1 < playlist.size) {
            currentIndex += 1
            startPlaybackAt(currentIndex, _state.value.reciterId)
          } else {
            _state.update { it.copy(isPlaying = false, isLoading = false) }
          }
        }
        setOnErrorListener { _, _, _ ->
          _state.update {
            it.copy(
              isLoading = false,
              isPlaying = false,
              errorMessage = "تعذر تشغيل التلاوة الصوتية، تأكد من الاتصال بالإنترنت.",
            )
          }
          true
        }
      }

    mediaPlayer = player
    runCatching {
        player.setDataSource(url)
        player.prepareAsync()
      }
      .onFailure {
        _state.update {
          it.copy(
            isLoading = false,
            isPlaying = false,
            errorMessage = "تعذر الاتصال بخادم التلاوة الصوتية.",
          )
        }
      }
  }

  private fun releasePlayer() {
    runCatching {
      mediaPlayer?.let { mp ->
        if (mp.isPlaying) mp.stop()
        mp.reset()
        mp.release()
      }
    }
    mediaPlayer = null
  }
}
