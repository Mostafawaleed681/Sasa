package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.local.ArabicTextUtils
import com.example.data.local.SurahCatalog
import com.example.data.model.QuranConstants

@Composable
fun AudioPlayerBar(
  audioState: AudioPlaybackState,
  onTogglePlayPause: () -> Unit,
  onNextAyah: () -> Unit,
  onPreviousAyah: () -> Unit,
  onToggleRepeat: () -> Unit,
  onStop: () -> Unit,
  onOpenCurrentSurah: ((surahNumber: Int, ayahNumber: Int) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val surahNum = audioState.currentSurahNumber
  val ayahNum = audioState.currentAyahNumber

  AnimatedVisibility(
    visible = surahNum != null && ayahNum != null,
    enter = slideInVertically { it },
    exit = slideOutVertically { it },
    modifier = modifier,
  ) {
    if (surahNum != null && ayahNum != null) {
      val surah = SurahCatalog.findSurah(surahNum)
      val reciter =
        QuranConstants.reciters.firstOrNull { it.id == audioState.reciterId }
          ?: QuranConstants.reciters.first()

      Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 6.dp,
        shadowElevation = 4.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier =
                Modifier.weight(1f)
                  .then(
                    if (onOpenCurrentSurah != null) {
                      Modifier.clickable { onOpenCurrentSurah(surahNum, ayahNum) }
                    } else Modifier
                  )
                  .padding(horizontal = 4.dp)
            ) {
              Text(
                text =
                  "سورة ${surah.arabicName} • الآية ${ArabicTextUtils.toArabicDigits(ayahNum)}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = reciter.nameArabic,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = onToggleRepeat,
                modifier = Modifier.testTag("audio_repeat_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Repeat,
                  contentDescription = "تكرار الآية",
                  tint =
                    if (audioState.repeatAyah) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.55f),
                )
              }

              IconButton(
                onClick = onPreviousAyah,
                modifier = Modifier.testTag("audio_prev_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.SkipNext,
                  contentDescription = stringResource(R.string.prev_ayah_cd),
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }

              IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.testTag("audio_play_pause_button"),
              ) {
                if (audioState.isLoading) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                  )
                } else {
                  Icon(
                    imageVector =
                      if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription =
                      if (audioState.isPlaying) stringResource(R.string.pause_cd)
                      else stringResource(R.string.play_cd),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                  )
                }
              }

              IconButton(
                onClick = onNextAyah,
                modifier = Modifier.testTag("audio_next_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.SkipPrevious,
                  contentDescription = stringResource(R.string.next_ayah_cd),
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }

              IconButton(
                onClick = onStop,
                modifier = Modifier.testTag("audio_stop_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "إيقاف التلاوة",
                  tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
              }
            }
          }

          audioState.errorMessage?.let { err ->
            Text(
              text = err,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
          }
        }
      }
    }
  }
}
