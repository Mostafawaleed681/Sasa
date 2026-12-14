package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.AudioPlayerBar
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.HomeSurahsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.theme.AlQuranTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SurahReaderViewModel

private sealed class TopTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  data object Surahs :
    TopTab(
      route = "tab_surahs",
      labelRes = R.string.tab_surahs,
      selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
      unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
      testTag = "nav_tab_surahs",
    )

  data object Search :
    TopTab(
      route = "tab_search",
      labelRes = R.string.tab_search,
      selectedIcon = Icons.Filled.Search,
      unselectedIcon = Icons.Outlined.Search,
      testTag = "nav_tab_search",
    )

  data object Bookmarks :
    TopTab(
      route = "tab_bookmarks",
      labelRes = R.string.tab_bookmarks,
      selectedIcon = Icons.Filled.Bookmark,
      unselectedIcon = Icons.Filled.BookmarkBorder,
      testTag = "nav_tab_bookmarks",
    )

  data object Settings :
    TopTab(
      route = "tab_settings",
      labelRes = R.string.tab_settings,
      selectedIcon = Icons.Filled.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      testTag = "nav_tab_settings",
    )
}

private val PopularOfflineSurahs = listOf(1, 18, 32, 36, 55, 56, 67, 112, 113, 114)
private val JuzAmmaSurahs = (78..114).toList()

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val app = application as AlQuranApplication

    setContent {
      val mainViewModel: MainViewModel =
        viewModel(
          factory =
            MainViewModel.Factory(
              repository = app.repository,
              preferencesRepository = app.preferencesRepository,
              audioPlayer = app.audioPlayer,
            )
        )
      val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()

      AlQuranTheme(themeMode = preferences.themeMode) {
        AlQuranAppRoot(app = app, mainViewModel = mainViewModel)
      }
    }
  }
}

@Composable
private fun AlQuranAppRoot(app: AlQuranApplication, mainViewModel: MainViewModel) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
  val filteredSurahs by mainViewModel.filteredSurahs.collectAsStateWithLifecycle()
  val surahSearchQuery by mainViewModel.surahSearchQuery.collectAsStateWithLifecycle()
  val surahFilter by mainViewModel.surahFilter.collectAsStateWithLifecycle()
  val cachedSurahs by mainViewModel.cachedSurahNumbers.collectAsStateWithLifecycle()
  val readSurahs by mainViewModel.readSurahNumbers.collectAsStateWithLifecycle()
  val bookmarks by mainViewModel.bookmarks.collectAsStateWithLifecycle()
  val ayahSearchQuery by mainViewModel.ayahSearchQuery.collectAsStateWithLifecycle()
  val ayahSearchResults by mainViewModel.ayahSearchResults.collectAsStateWithLifecycle()
  val downloadState by mainViewModel.downloadState.collectAsStateWithLifecycle()
  val audioState by mainViewModel.audioState.collectAsStateWithLifecycle()

  val tabs = listOf(TopTab.Surahs, TopTab.Search, TopTab.Bookmarks, TopTab.Settings)
  val isTopTabRoute = tabs.any { it.route == currentRoute }

  fun openReader(surahNumber: Int, ayahNumber: Int = 1) {
    navController.navigate("reader/$surahNumber?ayah=$ayahNumber")
  }

  fun selectTab(tab: TopTab) {
    navController.navigate(tab.route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 720.dp

    if (isTopTabRoute && useNavigationRail) {
      Row(
        modifier =
          Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
      ) {
        NavigationRail(
          modifier = Modifier.fillMaxHeight(),
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
          tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
              selected = selected,
              onClick = { selectTab(tab) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = stringResource(tab.labelRes),
                )
              },
              label = { Text(stringResource(tab.labelRes)) },
              modifier = Modifier.testTag(tab.testTag),
            )
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          Box(modifier = Modifier.weight(1f)) {
            AppNavHost(
              navController = navController,
              app = app,
              mainViewModel = mainViewModel,
              preferences = preferences,
              filteredSurahs = filteredSurahs,
              surahSearchQuery = surahSearchQuery,
              surahFilter = surahFilter,
              cachedSurahs = cachedSurahs,
              readSurahs = readSurahs,
              bookmarks = bookmarks,
              ayahSearchQuery = ayahSearchQuery,
              ayahSearchResults = ayahSearchResults,
              downloadState = downloadState,
              audioState = audioState,
              onOpenReader = ::openReader,
            )
          }
          AudioPlayerBar(
            audioState = audioState,
            onTogglePlayPause = mainViewModel::togglePlayPause,
            onNextAyah = mainViewModel::nextAyah,
            onPreviousAyah = mainViewModel::previousAyah,
            onToggleRepeat = mainViewModel::toggleRepeatAyah,
            onStop = mainViewModel::stopAudio,
            onOpenCurrentSurah = ::openReader,
          )
        }
      }
    } else {
      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (isTopTabRoute) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
              AudioPlayerBar(
                audioState = audioState,
                onTogglePlayPause = mainViewModel::togglePlayPause,
                onNextAyah = mainViewModel::nextAyah,
                onPreviousAyah = mainViewModel::previousAyah,
                onToggleRepeat = mainViewModel::toggleRepeatAyah,
                onStop = mainViewModel::stopAudio,
                onOpenCurrentSurah = ::openReader,
              )
              NavigationBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              ) {
                tabs.forEach { tab ->
                  val selected = currentRoute == tab.route
                  NavigationBarItem(
                    selected = selected,
                    onClick = { selectTab(tab) },
                    icon = {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = stringResource(tab.labelRes),
                      )
                    },
                    label = { Text(stringResource(tab.labelRes)) },
                    modifier = Modifier.testTag(tab.testTag),
                  )
                }
              }
            }
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          AppNavHost(
            navController = navController,
            app = app,
            mainViewModel = mainViewModel,
            preferences = preferences,
            filteredSurahs = filteredSurahs,
            surahSearchQuery = surahSearchQuery,
            surahFilter = surahFilter,
            cachedSurahs = cachedSurahs,
            readSurahs = readSurahs,
            bookmarks = bookmarks,
            ayahSearchQuery = ayahSearchQuery,
            ayahSearchResults = ayahSearchResults,
            downloadState = downloadState,
            audioState = audioState,
            onOpenReader = ::openReader,
          )
        }
      }
    }
  }
}

@Composable
private fun AppNavHost(
  navController: androidx.navigation.NavHostController,
  app: AlQuranApplication,
  mainViewModel: MainViewModel,
  preferences: com.example.data.local.UserPreferences,
  filteredSurahs: List<com.example.data.model.SurahInfo>,
  surahSearchQuery: String,
  surahFilter: com.example.ui.viewmodel.SurahFilter,
  cachedSurahs: Set<Int>,
  readSurahs: Set<Int>,
  bookmarks: List<com.example.data.local.BookmarkEntity>,
  ayahSearchQuery: String,
  ayahSearchResults: List<com.example.data.model.Ayah>,
  downloadState: com.example.ui.viewmodel.OfflineDownloadState,
  audioState: com.example.audio.AudioPlaybackState,
  onOpenReader: (Int, Int) -> Unit,
) {
  NavHost(navController = navController, startDestination = TopTab.Surahs.route) {
    composable(TopTab.Surahs.route) {
      HomeSurahsScreen(
        preferences = preferences,
        surahs = filteredSurahs,
        searchQuery = surahSearchQuery,
        selectedFilter = surahFilter,
        cachedSurahs = cachedSurahs,
        readSurahs = readSurahs,
        onSearchChange = mainViewModel::updateSurahSearch,
        onFilterChange = mainViewModel::updateSurahFilter,
        onOpenSurah = onOpenReader,
      )
    }

    composable(TopTab.Search.route) {
      SearchScreen(
        query = ayahSearchQuery,
        results = ayahSearchResults,
        cachedSurahCount = cachedSurahs.size,
        downloadState = downloadState,
        onQueryChange = mainViewModel::updateAyahSearch,
        onDownloadJuzAmma = {
          mainViewModel.downloadSurahBatch(JuzAmmaSurahs, "جزء عمّ")
        },
        onOpenAyah = onOpenReader,
      )
    }

    composable(TopTab.Bookmarks.route) {
      BookmarksScreen(
        bookmarks = bookmarks,
        readSurahCount = readSurahs.size,
        onOpenAyah = onOpenReader,
        onRemoveBookmark = mainViewModel::removeBookmark,
        onResetProgress = mainViewModel::resetReadProgress,
      )
    }

    composable(TopTab.Settings.route) {
      SettingsScreen(
        preferences = preferences,
        cachedSurahCount = cachedSurahs.size,
        downloadState = downloadState,
        onFontSizeChange = mainViewModel::setFontSize,
        onThemeModeChange = mainViewModel::setThemeMode,
        onReadingModeChange = mainViewModel::setReadingMode,
        onReciterChange = mainViewModel::setSelectedReciter,
        onDownloadPopularSurahs = {
          mainViewModel.downloadSurahBatch(PopularOfflineSurahs, "السور المختارة")
        },
        onDownloadJuzAmma = {
          mainViewModel.downloadSurahBatch(JuzAmmaSurahs, "جزء عمّ")
        },
      )
    }

    composable(
      route = "reader/{surahNumber}?ayah={ayahNumber}",
      arguments =
        listOf(
          navArgument("surahNumber") { type = NavType.IntType },
          navArgument("ayahNumber") {
            type = NavType.IntType
            defaultValue = 1
          },
        ),
    ) { entry ->
      val surahNumber = entry.arguments?.getInt("surahNumber") ?: 1
      val ayahNumber = entry.arguments?.getInt("ayahNumber") ?: 1

      val readerViewModel: SurahReaderViewModel =
        viewModel(
          key = "reader_$surahNumber",
          factory =
            SurahReaderViewModel.Factory(
              surahNumber = surahNumber,
              initialAyah = ayahNumber,
              repository = app.repository,
              preferencesRepository = app.preferencesRepository,
              audioPlayer = app.audioPlayer,
            ),
        )

      SurahReaderScreen(
        viewModel = readerViewModel,
        surahNumber = surahNumber,
        initialAyah = ayahNumber,
        preferences = preferences,
        audioState = audioState,
        onBack = { navController.popBackStack() },
        onNavigateToSurah = { nextSurah ->
          navController.navigate("reader/$nextSurah?ayah=1") {
            popUpTo("reader/$surahNumber?ayah=$ayahNumber") { inclusive = true }
          }
        },
        onFontSizeChange = mainViewModel::setFontSize,
        onThemeModeChange = mainViewModel::setThemeMode,
        onReadingModeChange = mainViewModel::setReadingMode,
        onReciterChange = mainViewModel::setSelectedReciter,
        onTogglePlayPause = mainViewModel::togglePlayPause,
        onNextAyah = mainViewModel::nextAyah,
        onPreviousAyah = mainViewModel::previousAyah,
        onToggleRepeat = mainViewModel::toggleRepeatAyah,
        onStopAudio = mainViewModel::stopAudio,
      )
    }
  }
}
