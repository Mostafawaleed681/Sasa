package com.example

import android.app.Application
import com.example.audio.QuranAudioPlayer
import com.example.data.local.QuranDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.AlQuranApi
import com.example.data.repository.QuranRepository

class AlQuranApplication : Application() {
  lateinit var repository: QuranRepository
    private set

  lateinit var preferencesRepository: UserPreferencesRepository
    private set

  lateinit var audioPlayer: QuranAudioPlayer
    private set

  override fun onCreate() {
    super.onCreate()
    val database = QuranDatabase.getInstance(this)
    val api = AlQuranApi.create()
    repository = QuranRepository(database.quranDao(), api)
    preferencesRepository = UserPreferencesRepository(this)
    audioPlayer = QuranAudioPlayer()
  }
}
