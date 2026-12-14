package com.example.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class SajdaInfo(val isSajda: Boolean = false)

class SajdaInfoAdapter {
  @FromJson
  fun fromJson(reader: JsonReader): SajdaInfo {
    return when (reader.peek()) {
      JsonReader.Token.BOOLEAN -> SajdaInfo(reader.nextBoolean())
      JsonReader.Token.BEGIN_OBJECT -> {
        reader.skipValue()
        SajdaInfo(true)
      }
      JsonReader.Token.NULL -> {
        reader.nextNull<Unit>()
        SajdaInfo(false)
      }
      else -> {
        reader.skipValue()
        SajdaInfo(false)
      }
    }
  }

  @ToJson
  fun toJson(writer: JsonWriter, value: SajdaInfo) {
    writer.value(value.isSajda)
  }
}

data class EditionsResponse(
  val code: Int,
  val status: String,
  val data: List<SurahEditionDto>,
)

data class SurahEditionDto(
  val number: Int,
  val name: String,
  val numberOfAyahs: Int,
  val ayahs: List<AyahDto>,
)

data class AyahDto(
  val number: Int,
  val text: String,
  val numberInSurah: Int,
  val juz: Int,
  val page: Int,
  val sajda: SajdaInfo = SajdaInfo(false),
)

interface AlQuranApi {
  @GET("surah/{surahNumber}/editions/quran-uthmani,ar.muyassar")
  suspend fun getSurahWithTafsir(@Path("surahNumber") surahNumber: Int): EditionsResponse

  companion object {
    private const val BASE_URL = "https://api.alquran.cloud/v1/"

    fun create(): AlQuranApi {
      val moshi =
        Moshi.Builder()
          .add(SajdaInfoAdapter())
          .addLast(KotlinJsonAdapterFactory())
          .build()

      val client =
        OkHttpClient.Builder()
          .connectTimeout(15, TimeUnit.SECONDS)
          .readTimeout(20, TimeUnit.SECONDS)
          .build()

      return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(AlQuranApi::class.java)
    }
  }
}
