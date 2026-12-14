package com.example.data.repository

import com.example.data.local.ArabicTextUtils
import com.example.data.local.BookmarkEntity
import com.example.data.local.QuranDao
import com.example.data.local.ReadSurahEntity
import com.example.data.local.SurahCatalog
import com.example.data.local.toEntity
import com.example.data.model.Ayah
import com.example.data.remote.AlQuranApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class QuranRepository(
  private val dao: QuranDao,
  private val api: AlQuranApi,
) {
  fun observeAyahsForSurah(surahNumber: Int): Flow<List<Ayah>> =
    dao.observeAyahsForSurah(surahNumber).map { list -> list.map { it.toDomain() } }

  fun observeCachedSurahNumbers(): Flow<Set<Int>> =
    dao.observeCachedSurahNumbers().map { it.toSet() }

  fun searchCachedAyahs(rawQuery: String): Flow<List<Ayah>> {
    val cleanQuery = ArabicTextUtils.stripTashkeel(rawQuery)
    return dao.searchCachedAyahs(cleanQuery).map { list -> list.map { it.toDomain() } }
  }

  fun observeAllBookmarks(): Flow<List<BookmarkEntity>> = dao.observeAllBookmarks()

  fun observeBookmarkedAyahNumbers(surahNumber: Int): Flow<Set<Int>> =
    dao.observeBookmarkedAyahNumbers(surahNumber).map { it.toSet() }

  fun observeReadSurahNumbers(): Flow<Set<Int>> =
    dao.observeReadSurahs().map { list -> list.map { it.surahNumber }.toSet() }

  suspend fun seedBundledStarterSurahsIfNeeded() =
    withContext(Dispatchers.IO) {
      val starterNumbers = listOf(1, 112, 113, 114)
      for (surahNum in starterNumbers) {
        if (dao.getAyahsForSurahOnce(surahNum).isEmpty()) {
          val fallback = SurahCatalog.getBundledFallbackAyahs(surahNum)
          if (fallback.isNotEmpty()) {
            dao.insertAyahs(fallback.map { it.toEntity() })
          }
        }
      }
    }

  suspend fun ensureSurahLoaded(surahNumber: Int, forceRefresh: Boolean = false): Result<Unit> =
    withContext(Dispatchers.IO) {
      val existing = dao.getAyahsForSurahOnce(surahNumber)
      if (existing.isNotEmpty() && !forceRefresh) {
        return@withContext Result.success(Unit)
      }

      runCatching {
          val response = api.getSurahWithTafsir(surahNumber)
          val uthmaniEdition = response.data.getOrNull(0)
            ?: error("تعذر تحميل النص العثماني للسورة")
          val tafsirEdition = response.data.getOrNull(1)

          val bismillahPrefix = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
          val ayahs =
            uthmaniEdition.ayahs.mapIndexed { index, dto ->
              val rawText = dto.text.trim()
              val displayText =
                if (surahNumber != 1 && surahNumber != 9 && dto.numberInSurah == 1 && rawText.startsWith(bismillahPrefix)) {
                  rawText.removePrefix(bismillahPrefix).trim()
                } else {
                  rawText
                }
              val tafsirText = tafsirEdition?.ayahs?.getOrNull(index)?.text?.trim().orEmpty()
              Ayah(
                surahNumber = surahNumber,
                numberInSurah = dto.numberInSurah,
                globalNumber = dto.number,
                textUthmani = displayText,
                textPlain = ArabicTextUtils.stripTashkeel(displayText),
                tafsirMuyassar = tafsirText,
                juz = dto.juz,
                page = dto.page,
                isSajda = dto.sajda.isSajda,
              )
            }

          dao.insertAyahs(ayahs.map { it.toEntity() })
        }
        .recoverCatching { throwable ->
          if (existing.isNotEmpty()) {
            return@recoverCatching Unit
          }
          val fallback = SurahCatalog.getBundledFallbackAyahs(surahNumber)
          if (fallback.isNotEmpty()) {
            dao.insertAyahs(fallback.map { it.toEntity() })
          } else {
            throw throwable
          }
        }
    }

  suspend fun toggleBookmark(ayah: Ayah) {
    val surah = SurahCatalog.findSurah(ayah.surahNumber)
    val existing =
      dao.getAyahsForSurahOnce(ayah.surahNumber) // keep check simple via query below
    val preview =
      if (ayah.textUthmani.length > 90) ayah.textUthmani.take(90) + "…" else ayah.textUthmani
    dao.insertBookmark(
      BookmarkEntity(
        surahNumber = ayah.surahNumber,
        ayahNumber = ayah.numberInSurah,
        surahName = surah.arabicName,
        ayahTextPreview = preview,
      )
    )
  }

  suspend fun setBookmark(ayah: Ayah, isBookmarked: Boolean) {
    if (isBookmarked) {
      val surah = SurahCatalog.findSurah(ayah.surahNumber)
      val preview =
        if (ayah.textUthmani.length > 100) ayah.textUthmani.take(100) + "…" else ayah.textUthmani
      dao.insertBookmark(
        BookmarkEntity(
          surahNumber = ayah.surahNumber,
          ayahNumber = ayah.numberInSurah,
          surahName = surah.arabicName,
          ayahTextPreview = preview,
        )
      )
    } else {
      dao.deleteBookmark(ayah.surahNumber, ayah.numberInSurah)
    }
  }

  suspend fun removeBookmark(surahNumber: Int, ayahNumber: Int) {
    dao.deleteBookmark(surahNumber, ayahNumber)
  }

  suspend fun markSurahVisited(surahNumber: Int) {
    dao.markSurahRead(ReadSurahEntity(surahNumber = surahNumber))
  }

  suspend fun resetReadProgress() {
    dao.clearReadProgress()
  }
}
