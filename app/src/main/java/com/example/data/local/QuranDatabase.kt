package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.Ayah
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "ayahs", primaryKeys = ["surahNumber", "numberInSurah"])
data class AyahEntity(
  val surahNumber: Int,
  val numberInSurah: Int,
  val globalNumber: Int,
  val textUthmani: String,
  val textPlain: String,
  val tafsirMuyassar: String,
  val juz: Int,
  val page: Int,
  val isSajda: Boolean,
) {
  fun toDomain(): Ayah =
    Ayah(
      surahNumber = surahNumber,
      numberInSurah = numberInSurah,
      globalNumber = globalNumber,
      textUthmani = textUthmani,
      textPlain = textPlain,
      tafsirMuyassar = tafsirMuyassar,
      juz = juz,
      page = page,
      isSajda = isSajda,
    )
}

fun Ayah.toEntity(): AyahEntity =
  AyahEntity(
    surahNumber = surahNumber,
    numberInSurah = numberInSurah,
    globalNumber = globalNumber,
    textUthmani = textUthmani,
    textPlain = textPlain,
    tafsirMuyassar = tafsirMuyassar,
    juz = juz,
    page = page,
    isSajda = isSajda,
  )

@Entity(tableName = "bookmarks", primaryKeys = ["surahNumber", "ayahNumber"])
data class BookmarkEntity(
  val surahNumber: Int,
  val ayahNumber: Int,
  val surahName: String,
  val ayahTextPreview: String,
  val note: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "read_surahs")
data class ReadSurahEntity(
  @PrimaryKey val surahNumber: Int,
  val lastReadAt: Long = System.currentTimeMillis(),
)

@Dao
interface QuranDao {
  @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
  fun observeAyahsForSurah(surahNumber: Int): Flow<List<AyahEntity>>

  @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
  suspend fun getAyahsForSurahOnce(surahNumber: Int): List<AyahEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAyahs(ayahs: List<AyahEntity>)

  @Query("SELECT DISTINCT surahNumber FROM ayahs")
  fun observeCachedSurahNumbers(): Flow<List<Int>>

  @Query(
    "SELECT * FROM ayahs WHERE textPlain LIKE '%' || :cleanQuery || '%' ORDER BY surahNumber ASC, numberInSurah ASC LIMIT 60"
  )
  fun searchCachedAyahs(cleanQuery: String): Flow<List<AyahEntity>>

  @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
  fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

  @Query("SELECT ayahNumber FROM bookmarks WHERE surahNumber = :surahNumber")
  fun observeBookmarkedAyahNumbers(surahNumber: Int): Flow<List<Int>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: BookmarkEntity)

  @Query("DELETE FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
  suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

  @Query("SELECT * FROM read_surahs ORDER BY lastReadAt DESC")
  fun observeReadSurahs(): Flow<List<ReadSurahEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun markSurahRead(entity: ReadSurahEntity)

  @Query("DELETE FROM read_surahs")
  suspend fun clearReadProgress()
}

@Database(
  entities = [AyahEntity::class, BookmarkEntity::class, ReadSurahEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class QuranDatabase : RoomDatabase() {
  abstract fun quranDao(): QuranDao

  companion object {
    @Volatile private var instance: QuranDatabase? = null

    fun getInstance(context: Context): QuranDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                QuranDatabase::class.java,
                "alquran_local.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
