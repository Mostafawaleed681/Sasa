package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ArabicTextUtils
import com.example.data.local.BookmarkEntity
import com.example.ui.theme.AmiriFontFamily

@Composable
fun BookmarksScreen(
  bookmarks: List<BookmarkEntity>,
  readSurahCount: Int,
  onOpenAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
  onRemoveBookmark: (surahNumber: Int, ayahNumber: Int) -> Unit,
  onResetProgress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showResetConfirm by remember { mutableStateOf(false) }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("إعادة ضبط الختمة") },
      text = { Text("هل تريد تصفير سجل السور المقروءة لبدء ختمة جديدة؟") },
      confirmButton = {
        TextButton(
          onClick = {
            onResetProgress()
            showResetConfirm = false
          }
        ) {
          Text("نعم، ابدأ من جديد")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) { Text("إلغاء") }
      },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "khatma_card") {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
          tonalElevation = 1.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = stringResource(R.string.khatma_progress_title),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text =
                    "قرأت ${ArabicTextUtils.toArabicDigits(readSurahCount)} من أصل ١١٤ سورة",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
              }
              if (readSurahCount > 0) {
                IconButton(
                  onClick = { showResetConfirm = true },
                  modifier = Modifier.testTag("reset_khatma_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "إعادة ضبط الختمة",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
            }
            LinearProgressIndicator(
              progress = { (readSurahCount / 114f).coerceIn(0f, 1f) },
              modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
            )
          }
        }
      }

      item(key = "bookmarks_title") {
        Text(
          text = "الآيات المحفوظة (${ArabicTextUtils.toArabicDigits(bookmarks.size)})",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      if (bookmarks.isEmpty()) {
        item(key = "empty_bookmarks") {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.BookmarkBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                modifier = Modifier.size(48.dp),
              )
              Text(
                text = stringResource(R.string.bookmarks_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )
              Text(
                text = stringResource(R.string.bookmarks_empty_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(bookmarks, key = { "${it.surahNumber}_${it.ayahNumber}" }) { bookmark ->
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onOpenAyah(bookmark.surahNumber, bookmark.ayahNumber) }
                .testTag("bookmark_item_${bookmark.surahNumber}_${bookmark.ayahNumber}"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text =
                    "سورة ${bookmark.surahName} • الآية ${ArabicTextUtils.toArabicDigits(bookmark.ayahNumber)}",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                )
                IconButton(
                  onClick = { onRemoveBookmark(bookmark.surahNumber, bookmark.ayahNumber) },
                  modifier =
                    Modifier.testTag("delete_bookmark_${bookmark.surahNumber}_${bookmark.ayahNumber}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "حذف المحفوظة",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Text(
                text = bookmark.ayahTextPreview,
                style =
                  MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 36.sp,
                  ),
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}
