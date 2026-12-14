package com.example.data.model

data class SurahInfo(
  val number: Int,
  val arabicName: String,
  val cleanName: String,
  val revelationType: RevelationType,
  val ayahCount: Int,
  val startJuz: Int,
  val startPage: Int,
)

enum class RevelationType {
  MECCAN,
  MEDINAN,
}

data class JuzInfo(
  val number: Int,
  val arabicName: String,
  val startSurah: Int,
  val startAyah: Int,
  val startDescription: String,
)

data class Ayah(
  val surahNumber: Int,
  val numberInSurah: Int,
  val globalNumber: Int,
  val textUthmani: String,
  val textPlain: String,
  val tafsirMuyassar: String,
  val juz: Int,
  val page: Int,
  val isSajda: Boolean,
)

data class Reciter(
  val id: String,
  val nameArabic: String,
  val styleArabic: String,
)

enum class MushafThemeMode(val labelArabic: String) {
  PARCHMENT("ورقي دافئ"),
  LIGHT("نهاري ناصع"),
  NIGHT("ليلي مريح"),
}

enum class ReadingMode(val labelArabic: String) {
  VERSE_BY_VERSE("آية بآية"),
  CONTINUOUS_MUSHAF("صفحة مصحف"),
}

object QuranConstants {
  val reciters =
    listOf(
      Reciter("ar.alafasy", "مشاري راشد العفاسي", "مرتل"),
      Reciter("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "مرتل"),
      Reciter("ar.husary", "محمود خليل الحصري", "مرتل"),
      Reciter("ar.mahermuaiqly", "ماهر المعيقلي", "مرتل"),
      Reciter("ar.minshawi", "محمد صديق المنشاوي", "مرتل"),
    )

  fun audioUrlForAyah(reciterId: String, globalAyahNumber: Int): String =
    "https://cdn.islamic.network/quran/audio/128/$reciterId/$globalAyahNumber.mp3"
}
