package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.local.ArabicTextUtils
import com.example.data.local.SurahCatalog
import com.example.data.local.UserPreferences
import com.example.data.model.Ayah
import com.example.data.model.MushafThemeMode
import com.example.data.model.QuranConstants
import com.example.data.model.ReadingMode
import com.example.data.model.SurahInfo
import com.example.ui.components.SurahOrnamentalHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.viewmodel.ReaderUiState
import com.example.ui.viewmodel.SurahReaderViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
  viewModel: SurahReaderViewModel,
  surahNumber: Int,
  initialAyah: Int,
  preferences: UserPreferences,
  audioState: AudioPlaybackState,
  onBack: () -> Unit,
  onNavigateToSurah: (Int) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onThemeModeChange: (MushafThemeMode) -> Unit,
  onReadingModeChange: (ReadingMode) -> Unit,
  onReciterChange: (String) -> Unit,
  onTogglePlayPause: () -> Unit,
  onNextAyah: () -> Unit,
  onPreviousAyah: () -> Unit,
  onToggleRepeat: () -> Unit,
  onStopAudio: () -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val bookmarkedAyahs by viewModel.bookmarkedAyahs.collectAsStateWithLifecycle()
  val selectedAyah by viewModel.selectedAyahForDetails.collectAsStateWithLifecycle()

  var showReaderSettings by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()
  val context = LocalContext.current
  @Suppress("DEPRECATION") val clipboardManager = LocalClipboardManager.current

  val surahMeta = remember(surahNumber) { SurahCatalog.findSurah(surahNumber) }

  // Scroll to initialAyah when loaded
  var didInitialScroll by remember(surahNumber) { mutableStateOf(false) }
  LaunchedEffect(uiState, initialAyah) {
    val success = uiState as? ReaderUiState.Success ?: return@LaunchedEffect
    if (!didInitialScroll && initialAyah > 1 && preferences.readingMode == ReadingMode.VERSE_BY_VERSE) {
      val idx = success.ayahs.indexOfFirst { it.numberInSurah == initialAyah }
      if (idx >= 0) {
        listState.scrollToItem(idx + 1) // +1 for header
      }
      didInitialScroll = true
    } else if (!didInitialScroll) {
      didInitialScroll = true
    }
  }

  // Follow currently recited Ayah smoothly in Verse-by-Verse mode
  LaunchedEffect(audioState.currentSurahNumber, audioState.currentAyahNumber) {
    val success = uiState as? ReaderUiState.Success ?: return@LaunchedEffect
    if (
      audioState.currentSurahNumber == surahNumber &&
        audioState.currentAyahNumber != null &&
        preferences.readingMode == ReadingMode.VERSE_BY_VERSE
    ) {
      val idx = success.ayahs.indexOfFirst { it.numberInSurah == audioState.currentAyahNumber }
      if (idx >= 0) {
        listState.animateScrollToItem(idx + 1)
      }
    }
  }

  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "سورة ${surahMeta.arabicName}",
              style =
                MaterialTheme.typography.titleLarge.copy(
                  fontFamily = AmiriFontFamily,
                  fontSize = 22.sp,
                ),
            )
            Text(
              text =
                "${stringResource(R.string.juz_label)} ${ArabicTextUtils.toArabicDigits(surahMeta.startJuz)} • ${ArabicTextUtils.toArabicDigits(surahMeta.ayahCount)} ${stringResource(R.string.ayahs_count_suffix)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("reader_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.back_cd),
            )
          }
        },
        actions = {
          IconButton(
            onClick = { viewModel.playFromAyah(1) },
            modifier = Modifier.testTag("reader_play_surah_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.PlayCircleOutline,
              contentDescription = stringResource(R.string.play_cd),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = {
              val nextMode =
                if (preferences.readingMode == ReadingMode.VERSE_BY_VERSE)
                  ReadingMode.CONTINUOUS_MUSHAF
                else ReadingMode.VERSE_BY_VERSE
              onReadingModeChange(nextMode)
            },
            modifier = Modifier.testTag("reader_mode_toggle"),
          ) {
            Icon(
              imageVector =
                if (preferences.readingMode == ReadingMode.VERSE_BY_VERSE)
                  Icons.AutoMirrored.Filled.MenuBook
                else Icons.Filled.ViewAgenda,
              contentDescription = "تبديل نمط العرض",
            )
          }
          IconButton(
            onClick = { showReaderSettings = true },
            modifier = Modifier.testTag("reader_settings_button"),
          ) {
            Icon(imageVector = Icons.Filled.Tune, contentDescription = "إعدادات القراءة")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
      )
    },
    bottomBar = {
      Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
        AudioPlayerBar(
          audioState = audioState,
          onTogglePlayPause = onTogglePlayPause,
          onNextAyah = onNextAyah,
          onPreviousAyah = onPreviousAyah,
          onToggleRepeat = onToggleRepeat,
          onStop = onStopAudio,
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      when (val state = uiState) {
        ReaderUiState.Loading -> {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = "جاري تحميل سورة ${surahMeta.arabicName}...",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        is ReaderUiState.Error -> {
          Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Filled.MenuBook,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
              modifier = Modifier.size(52.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = state.message,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = { viewModel.loadSurah(forceRefresh = true) },
              modifier = Modifier.testTag("reader_retry_button"),
            ) {
              Text(stringResource(R.string.retry))
            }
          }
        }

        is ReaderUiState.Success -> {
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().widthIn(max = 780.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item(key = "surah_header_${state.surah.number}") {
              SurahOrnamentalHeader(
                surahName = state.surah.arabicName,
                revelationType = state.surah.revelationType,
                ayahCount = state.surah.ayahCount,
                startJuz = state.surah.startJuz,
                showBismillah = state.surah.number != 1 && state.surah.number != 9,
              )
            }

            if (preferences.readingMode == ReadingMode.VERSE_BY_VERSE) {
              items(
                items = state.ayahs,
                key = { "ayah_${it.surahNumber}_${it.numberInSurah}" },
              ) { ayah ->
                val isPlayingThis =
                  audioState.currentSurahNumber == ayah.surahNumber &&
                    audioState.currentAyahNumber == ayah.numberInSurah
                val isBookmarked = bookmarkedAyahs.contains(ayah.numberInSurah)

                VerseCardItem(
                  ayah = ayah,
                  fontSizeSp = preferences.fontSizeSp,
                  isPlaying = isPlayingThis && audioState.isPlaying,
                  isActiveAudio = isPlayingThis,
                  isBookmarked = isBookmarked,
                  onPlayClick = {
                    if (isPlayingThis) {
                      onTogglePlayPause()
                    } else {
                      viewModel.saveLastReadAyah(ayah.numberInSurah)
                      viewModel.playFromAyah(ayah.numberInSurah)
                    }
                  },
                  onTafsirClick = {
                    viewModel.saveLastReadAyah(ayah.numberInSurah)
                    viewModel.selectAyahDetails(ayah)
                  },
                  onBookmarkClick = {
                    viewModel.toggleBookmark(ayah)
                    viewModel.saveLastReadAyah(ayah.numberInSurah)
                  },
                )
              }
            } else {
              val pages = state.ayahs.groupBy { it.page }.toList()
              items(pages, key = { (pageNum, _) -> "page_$pageNum" }) { (pageNum, pageAyahs) ->
                ContinuousMushafPageCard(
                  pageNumber = pageNum,
                  ayahs = pageAyahs,
                  fontSizeSp = preferences.fontSizeSp,
                  activeAudioAyah =
                    if (audioState.currentSurahNumber == surahNumber) audioState.currentAyahNumber
                    else null,
                  bookmarkedAyahs = bookmarkedAyahs,
                  onAyahClick = { ayah ->
                    viewModel.saveLastReadAyah(ayah.numberInSurah)
                    viewModel.selectAyahDetails(ayah)
                  },
                )
              }
            }

            item(key = "surah_nav_footer") {
              SurahNavigationFooter(
                surah = state.surah,
                onPreviousSurah = {
                  if (state.surah.number > 1) onNavigateToSurah(state.surah.number - 1)
                },
                onNextSurah = {
                  if (state.surah.number < 114) onNavigateToSurah(state.surah.number + 1)
                },
              )
            }
          }
        }
      }
    }
  }

  // Ayah Details & Tafsir Bottom Sheet
  selectedAyah?.let { ayah ->
    val isBookmarked = bookmarkedAyahs.contains(ayah.numberInSurah)
    val isPlayingThis =
      audioState.currentSurahNumber == ayah.surahNumber &&
        audioState.currentAyahNumber == ayah.numberInSurah &&
        audioState.isPlaying

    ModalBottomSheet(
      onDismissRequest = { viewModel.selectAyahDetails(null) },
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text =
              "سورة ${surahMeta.arabicName} • الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text =
              "${stringResource(R.string.juz_label)} ${ArabicTextUtils.toArabicDigits(ayah.juz)} • ${stringResource(R.string.page_label)} ${ArabicTextUtils.toArabicDigits(ayah.page)}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
          Text(
            text =
              "${ayah.textUthmani} ﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾",
            style =
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = AmiriFontFamily,
                fontSize = 22.sp,
                lineHeight = 40.sp,
              ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = {
              if (isPlayingThis) onTogglePlayPause() else viewModel.playFromAyah(ayah.numberInSurah)
            },
            modifier = Modifier.weight(1f).testTag("sheet_play_ayah_button"),
          ) {
            Icon(
              imageVector = if (isPlayingThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isPlayingThis) "إيقاف" else "استماع")
          }

          OutlinedButton(
            onClick = { viewModel.toggleBookmark(ayah) },
            modifier = Modifier.weight(1f).testTag("sheet_bookmark_button"),
          ) {
            Icon(
              imageVector =
                if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isBookmarked) "محفوظة" else "حفظ")
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              val copyText =
                "${ayah.textUthmani} ﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾\n[سورة ${surahMeta.arabicName}]"
              clipboardManager.setText(AnnotatedString(copyText))
              viewModel.selectAyahDetails(null)
              scope.launch { snackbarHostState.showSnackbar("تم نسخ الآية الكريمة") }
            },
            modifier = Modifier.weight(1f).testTag("sheet_copy_ayah_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("نسخ")
          }

          OutlinedButton(
            onClick = {
              val shareText =
                "${ayah.textUthmani} ﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾\n\n— سورة ${surahMeta.arabicName} (القرآن الكريم)"
              val sendIntent =
                Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_TEXT, shareText)
                }
              context.startActivity(Intent.createChooser(sendIntent, "مشاركة الآية"))
            },
            modifier = Modifier.weight(1f).testTag("sheet_share_ayah_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Share,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("مشاركة")
          }
        }

        if (ayah.tafsirMuyassar.isNotBlank()) {
          HorizontalDivider()
          Text(
            text = stringResource(R.string.tafsir_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.secondary,
          )
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
          ) {
            Text(
              text = ayah.tafsirMuyassar,
              style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.fillMaxWidth().padding(14.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
      }
    }
  }

  // Reader Quick Display & Reciter Settings Sheet
  if (showReaderSettings) {
    ModalBottomSheet(
      onDismissRequest = { showReaderSettings = false },
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "إعدادات القراءة والتلاوة",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("حجم الخط", style = MaterialTheme.typography.titleSmall)
            Text(
              text = ArabicTextUtils.toArabicDigits(preferences.fontSizeSp.toInt()),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Slider(
            value = preferences.fontSizeSp,
            onValueChange = onFontSizeChange,
            valueRange = 18f..38f,
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("مظهر المصحف", style = MaterialTheme.typography.titleSmall)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MushafThemeMode.entries.forEach { mode ->
              val selected = preferences.themeMode == mode
              Surface(
                modifier =
                  Modifier.weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onThemeModeChange(mode) },
                shape = RoundedCornerShape(12.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceContainerLow,
                border =
                  if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                  else null,
              ) {
                Text(
                  text = mode.labelArabic,
                  style = MaterialTheme.typography.labelMedium,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                )
              }
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(stringResource(R.string.reciter_title), style = MaterialTheme.typography.titleSmall)
          QuranConstants.reciters.forEach { reciter ->
            val selected = preferences.selectedReciterId == reciter.id
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onReciterChange(reciter.id) }
                  .padding(vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = selected,
                onClick = { onReciterChange(reciter.id) },
              )
              Text(
                text = reciter.nameArabic,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun VerseCardItem(
  ayah: Ayah,
  fontSizeSp: Float,
  isPlaying: Boolean,
  isActiveAudio: Boolean,
  isBookmarked: Boolean,
  onPlayClick: () -> Unit,
  onTafsirClick: () -> Unit,
  onBookmarkClick: () -> Unit,
) {
  val containerColor =
    when {
      isActiveAudio -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
      isBookmarked -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f)
      else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onTafsirClick)
        .testTag("ayah_card_${ayah.numberInSurah}"),
    shape = RoundedCornerShape(20.dp),
    color = containerColor,
    border =
      if (isActiveAudio) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
      else BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    tonalElevation = if (isActiveAudio) 2.dp else 0.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      val annotatedVerse = buildAnnotatedString {
        append(ayah.textUthmani)
        append("  ")
        withStyle(
          SpanStyle(
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
          )
        ) {
          append("﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾")
        }
      }

      Text(
        text = annotatedVerse,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = AmiriFontFamily,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.85f).sp,
          ),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Start,
        modifier = Modifier.fillMaxWidth(),
      )

      if (ayah.isSajda) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = "۩ موضع سجدة تلاوة",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            "${stringResource(R.string.page_label)} ${ArabicTextUtils.toArabicDigits(ayah.page)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(
            onClick = onPlayClick,
            modifier = Modifier.testTag("play_ayah_${ayah.numberInSurah}"),
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
              contentDescription =
                if (isPlaying) stringResource(R.string.pause_cd)
                else stringResource(R.string.play_cd),
              tint = MaterialTheme.colorScheme.primary,
            )
          }

          IconButton(
            onClick = onTafsirClick,
            modifier = Modifier.testTag("tafsir_ayah_${ayah.numberInSurah}"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.MenuBook,
              contentDescription = stringResource(R.string.tafsir_title),
              tint = MaterialTheme.colorScheme.secondary,
            )
          }

          IconButton(
            onClick = onBookmarkClick,
            modifier = Modifier.testTag("bookmark_ayah_${ayah.numberInSurah}"),
          ) {
            Icon(
              imageVector =
                if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
              contentDescription = stringResource(R.string.bookmark_cd),
              tint =
                if (isBookmarked) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ContinuousMushafPageCard(
  pageNumber: Int,
  ayahs: List<Ayah>,
  fontSizeSp: Float,
  activeAudioAyah: Int?,
  bookmarkedAyahs: Set<Int>,
  onAyahClick: (Ayah) -> Unit,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val highlightBg = MaterialTheme.colorScheme.primaryContainer
  val goldColor = MaterialTheme.colorScheme.secondary
  val normalColor = MaterialTheme.colorScheme.onSurface

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, goldColor.copy(alpha = 0.4f)),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      val annotatedPage =
        buildAnnotatedString {
          ayahs.forEachIndexed { index, ayah ->
            val isActive = activeAudioAyah == ayah.numberInSurah
            val isBookmarked = bookmarkedAyahs.contains(ayah.numberInSurah)
            withLink(
              LinkAnnotation.Clickable(
                tag = "ayah_${ayah.numberInSurah}",
                styles = TextLinkStyles(style = SpanStyle()),
                linkInteractionListener = { onAyahClick(ayah) },
              )
            ) {
              withStyle(
                SpanStyle(
                  color = if (isActive) primaryColor else normalColor,
                  background =
                    if (isActive) highlightBg.copy(alpha = 0.7f)
                    else androidx.compose.ui.graphics.Color.Transparent,
                )
              ) {
                append(ayah.textUthmani)
              }
              append(" ")
              withStyle(
                SpanStyle(
                  color = if (isBookmarked) primaryColor else goldColor,
                  fontWeight = FontWeight.Bold,
                )
              ) {
                append("﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾")
              }
            }
            if (index < ayahs.lastIndex) {
              append(" ")
            }
          }
        }

      Text(
        text = annotatedPage,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = AmiriFontFamily,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.95f).sp,
          ),
        textAlign = TextAlign.Justify,
        modifier = Modifier.fillMaxWidth(),
      )

      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        ) {
          Text(
            text =
              "— ${stringResource(R.string.page_label)} ${ArabicTextUtils.toArabicDigits(pageNumber)} —",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SurahNavigationFooter(
  surah: SurahInfo,
  onPreviousSurah: () -> Unit,
  onNextSurah: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (surah.number > 1) {
      val prev = SurahCatalog.findSurah(surah.number - 1)
      OutlinedButton(
        onClick = onPreviousSurah,
        modifier = Modifier.weight(1f).testTag("prev_surah_button"),
      ) {
        Text("السابقة: ${prev.arabicName}", maxLines = 1)
      }
    }
    if (surah.number < 114) {
      val next = SurahCatalog.findSurah(surah.number + 1)
      Button(
        onClick = onNextSurah,
        modifier = Modifier.weight(1f).testTag("next_surah_button"),
      ) {
        Text("التالية: ${next.arabicName}", maxLines = 1)
      }
    }
  }
}
