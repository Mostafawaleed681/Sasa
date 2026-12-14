package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ArabicTextUtils
import com.example.data.local.SurahCatalog
import com.example.data.local.UserPreferences
import com.example.data.model.JuzInfo
import com.example.data.model.RevelationType
import com.example.data.model.SurahInfo
import com.example.ui.components.SurahNumberBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.viewmodel.SurahFilter

private val QuickSurahNumbers = listOf(1, 18, 36, 55, 56, 67, 112)

@Composable
fun HomeSurahsScreen(
  preferences: UserPreferences,
  surahs: List<SurahInfo>,
  searchQuery: String,
  selectedFilter: SurahFilter,
  cachedSurahs: Set<Int>,
  readSurahs: Set<Int>,
  onSearchChange: (String) -> Unit,
  onFilterChange: (SurahFilter) -> Unit,
  onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val lastSurah = SurahCatalog.findSurah(preferences.lastReadSurah)

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "hero_banner") {
        HeroContinueReadingCard(
          lastSurah = lastSurah,
          lastAyah = preferences.lastReadAyah,
          onContinueClick = { onOpenSurah(lastSurah.number, preferences.lastReadAyah) },
        )
      }

      item(key = "quick_surahs") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "سور مختارة",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(QuickSurahNumbers, key = { it }) { surahNum ->
              val info = SurahCatalog.findSurah(surahNum)
              Surface(
                modifier =
                  Modifier.clip(RoundedCornerShape(14.dp))
                    .minimumInteractiveComponentSize()
                    .clickable { onOpenSurah(info.number, 1) }
                    .testTag("quick_surah_${info.number}"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                tonalElevation = 1.dp,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = "سورة ${info.arabicName}",
                    style =
                      MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                      ),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
              }
            }
          }
        }
      }

      item(key = "search_and_filters") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth().testTag("surah_search_input"),
            placeholder = {
              Text(
                text = stringResource(R.string.search_surah_hint),
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onSearchChange("") },
                  modifier = Modifier.testTag("clear_surah_search_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Clear,
                    contentDescription = "مسح البحث",
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
              ),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SurahFilter.entries, key = { it.name }) { filter ->
              val selected = selectedFilter == filter
              FilterChip(
                selected = selected,
                onClick = { onFilterChange(filter) },
                modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
                label = {
                  val labelText =
                    if (filter == SurahFilter.ALL) stringResource(R.string.filter_all)
                    else if (filter == SurahFilter.JUZ) stringResource(R.string.filter_juz)
                    else filter.labelArabic
                  Text(text = labelText, style = MaterialTheme.typography.labelLarge)
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  ),
              )
            }
          }
        }
      }

      if (selectedFilter == SurahFilter.JUZ) {
        items(SurahCatalog.allJuz, key = { "juz_${it.number}" }) { juz ->
          JuzRowCard(juz = juz, onClick = { onOpenSurah(juz.startSurah, juz.startAyah) })
        }
      } else if (surahs.isEmpty()) {
        item(key = "empty_surah_search") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "لم يتم العثور على سورة مطابقة لبحثك",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        items(surahs, key = { "surah_${it.number}" }) { surah ->
          SurahRowCard(
            surah = surah,
            isCached = cachedSurahs.contains(surah.number),
            isRead = readSurahs.contains(surah.number),
            isLastRead = preferences.lastReadSurah == surah.number,
            onClick = { onOpenSurah(surah.number, 1) },
          )
        }
      }

      item(key = "home_developer_footer") {
        Text(
          text = stringResource(R.string.developer_credit),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp).testTag("home_developer_credit"),
        )
      }
    }
  }
}

@Composable
private fun HeroContinueReadingCard(
  lastSurah: SurahInfo,
  lastAyah: Int,
  onContinueClick: () -> Unit,
) {
  Card(
    modifier =
      Modifier.fillMaxWidth()
        .height(196.dp)
        .clip(RoundedCornerShape(24.dp))
        .clickable(onClick = onContinueClick)
        .testTag("continue_reading_card"),
    shape = RoundedCornerShape(24.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_quran_hero),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(
                  Color(0xB3072A1E),
                  Color(0xCC06241A),
                )
              )
            )
      )

      Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = stringResource(R.string.app_name),
              style =
                MaterialTheme.typography.headlineMedium.copy(
                  fontFamily = AmiriFontFamily,
                  fontSize = 28.sp,
                ),
              color = Color(0xFFFAF6EE),
            )
            Text(
              text = "نورٌ وهُدىً للقلوب • ${stringResource(R.string.developer_credit)}",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFE6C88A),
            )
          }
          Surface(
            shape = CircleShape,
            color = Color(0x33FAF6EE),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.MenuBook,
              contentDescription = null,
              tint = Color(0xFFF3D598),
              modifier = Modifier.padding(10.dp).size(24.dp),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xE8FAF6EE),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Bookmark,
                contentDescription = null,
                tint = Color(0xFF0E5A43),
                modifier = Modifier.size(20.dp),
              )
              Column {
                Text(
                  text = stringResource(R.string.continue_reading),
                  style = MaterialTheme.typography.labelMedium,
                  color = Color(0xFF546159),
                )
                Text(
                  text =
                    "سورة ${lastSurah.arabicName} • الآية ${ArabicTextUtils.toArabicDigits(lastAyah)}",
                  style =
                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFF1B241F),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(12.dp))
                  .background(Color(0xFF0E5A43))
                  .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = "اقرأ الآن",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFAF6EE),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SurahRowCard(
  surah: SurahInfo,
  isCached: Boolean,
  isRead: Boolean,
  isLastRead: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("surah_item_${surah.number}"),
    shape = RoundedCornerShape(18.dp),
    color =
      if (isLastRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
      else MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation = if (isLastRead) 2.dp else 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SurahNumberBadge(number = surah.number, highlighted = isLastRead)

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "سورة ${surah.arabicName}",
            style =
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = AmiriFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (isRead) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = "مقروءة",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(2.dp))
        val revText =
          if (surah.revelationType == RevelationType.MECCAN) stringResource(R.string.meccan)
          else stringResource(R.string.medinan)
        Text(
          text =
            "$revText • ${ArabicTextUtils.toArabicDigits(surah.ayahCount)} ${stringResource(R.string.ayahs_count_suffix)} • ${stringResource(R.string.page_label)} ${ArabicTextUtils.toArabicDigits(surah.startPage)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (isCached) {
        Icon(
          imageVector = Icons.Filled.CloudDone,
          contentDescription = "متاحة بدون إنترنت",
          tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun JuzRowCard(juz: JuzInfo, onClick: () -> Unit) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("juz_item_${juz.number}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SurahNumberBadge(number = juz.number, highlighted = false)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = juz.arabicName,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "يبدأ من ${juz.startDescription}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
