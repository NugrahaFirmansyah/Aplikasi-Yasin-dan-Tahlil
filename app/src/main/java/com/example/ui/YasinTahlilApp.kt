package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.KeepScreenOnEffect
import com.example.ui.components.ReadingSettingsSheet
import com.example.ui.screens.DoaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TahlilScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.YasinScreen
import com.example.ui.theme.YasinTahlilTheme

object AppRoutes {
    const val HOME = "home"
    const val YASIN = "yasin"
    const val TAHLIL = "tahlil"
    const val DOA = "doa"
    const val TASBIH = "tasbih"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopDestinations = listOf(
    NavDestinationItem(
        route = AppRoutes.HOME,
        label = "Beranda",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    NavDestinationItem(
        route = AppRoutes.YASIN,
        label = "Yasin",
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
    ),
    NavDestinationItem(
        route = AppRoutes.TAHLIL,
        label = "Tahlil",
        selectedIcon = Icons.Filled.FormatListNumbered,
        unselectedIcon = Icons.Outlined.FormatListNumbered
    ),
    NavDestinationItem(
        route = AppRoutes.DOA,
        label = "Doa",
        selectedIcon = Icons.Filled.VolunteerActivism,
        unselectedIcon = Icons.Outlined.VolunteerActivism
    ),
    NavDestinationItem(
        route = AppRoutes.TASBIH,
        label = "Tasbih",
        selectedIcon = Icons.Filled.RadioButtonChecked,
        unselectedIcon = Icons.Outlined.RadioButtonChecked
    )
)

@Composable
fun YasinTahlilApp(
    viewModel: ReaderViewModel = viewModel()
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val inlineTahlilCounts by viewModel.inlineTahlilCounts.collectAsStateWithLifecycle()
    val yasinSearchQuery by viewModel.yasinSearchQuery.collectAsStateWithLifecycle()
    val selectedPhraseIndex by viewModel.selectedPhraseIndex.collectAsStateWithLifecycle()

    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var pendingYasinScroll by rememberSaveable { mutableStateOf<Int?>(null) }
    var pendingTahlilScroll by rememberSaveable { mutableStateOf<Int?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME

    LaunchedEffect(audioState.errorMessage) {
        val error = audioState.errorMessage
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error)
            viewModel.clearAudioError()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isReadingRoute = currentRoute in listOf(AppRoutes.YASIN, AppRoutes.TAHLIL, AppRoutes.DOA)
    KeepScreenOnEffect(enabled = (preferences.keepScreenOn && isReadingRoute) || audioState.isPlaying)

    YasinTahlilTheme(themeMode = preferences.themeMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail) {
                        Column {
                            AudioMiniPlayerBar(
                                audioState = audioState,
                                onTogglePlayPause = viewModel::toggleAudioPlayPause,
                                onPrevious = viewModel::skipPreviousAudio,
                                onNext = viewModel::skipNextAudio,
                                onClose = viewModel::stopAudio
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 3.dp
                            ) {
                                TopDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            TopDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_rail_${dest.route}")
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.HOME,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(AppRoutes.HOME) {
                                HomeScreen(
                                    preferences = preferences,
                                    yasinAyahs = viewModel.yasinAyahs,
                                    onOpenYasin = { startAyah ->
                                        pendingYasinScroll = startAyah
                                        navigateToTab(AppRoutes.YASIN)
                                    },
                                    onOpenTahlil = { startStep ->
                                        pendingTahlilScroll = startStep
                                        navigateToTab(AppRoutes.TAHLIL)
                                    },
                                    onOpenDoa = { navigateToTab(AppRoutes.DOA) },
                                    onOpenTasbih = { navigateToTab(AppRoutes.TASBIH) },
                                    onPlayYasinAudio = {
                                        viewModel.playYasinFromAyah(preferences.lastReadYasinAyah)
                                        pendingYasinScroll = preferences.lastReadYasinAyah
                                        navigateToTab(AppRoutes.YASIN)
                                    },
                                    onOpenSettings = { showSettingsSheet = true }
                                )
                            }

                            composable(AppRoutes.YASIN) {
                                YasinScreen(
                                    ayahs = viewModel.yasinAyahs,
                                    bismillahArabic = viewModel.bismillahArabic,
                                    bismillahLatin = viewModel.bismillahLatin,
                                    bismillahTranslation = viewModel.bismillahTranslation,
                                    preferences = preferences,
                                    audioState = audioState,
                                    searchQuery = yasinSearchQuery,
                                    scrollToAyah = pendingYasinScroll,
                                    onScrollHandled = { pendingYasinScroll = null },
                                    onSearchQueryChange = viewModel::updateYasinSearch,
                                    onMarkLastRead = viewModel::markLastReadYasin,
                                    onToggleBookmark = viewModel::toggleBookmarkYasin,
                                    onPlayYasinFromAyah = viewModel::playYasinFromAyah,
                                    onDownloadYasinOffline = viewModel::downloadYasinOffline,
                                    onOpenSettings = { showSettingsSheet = true },
                                    onOpenDoaYasin = { navigateToTab(AppRoutes.DOA) },
                                    onOpenTahlil = { navigateToTab(AppRoutes.TAHLIL) }
                                )
                            }

                            composable(AppRoutes.TAHLIL) {
                                TahlilScreen(
                                    items = viewModel.tahlilItems,
                                    preferences = preferences,
                                    audioState = audioState,
                                    inlineCounts = inlineTahlilCounts,
                                    scrollToStep = pendingTahlilScroll,
                                    onScrollHandled = { pendingTahlilScroll = null },
                                    onMarkLastReadStep = viewModel::markLastReadTahlil,
                                    onPlayTahlilFromStep = viewModel::playTahlilFromStep,
                                    onIncrementInlineCount = viewModel::incrementInlineTahlilCount,
                                    onResetInlineCount = viewModel::resetInlineTahlilCount,
                                    onOpenSettings = { showSettingsSheet = true }
                                )
                            }

                            composable(AppRoutes.DOA) {
                                DoaScreen(
                                    doaItems = viewModel.doaItems,
                                    preferences = preferences,
                                    audioState = audioState,
                                    onPlayDoa = viewModel::playDoa,
                                    onOpenSettings = { showSettingsSheet = true }
                                )
                            }

                            composable(AppRoutes.TASBIH) {
                                TasbihScreen(
                                    preferences = preferences,
                                    phrases = viewModel.tasbihPhrases,
                                    selectedPhraseIndex = selectedPhraseIndex,
                                    onSelectPhrase = viewModel::selectTasbihPhrase,
                                    onSelectTarget = viewModel::setTasbihTarget,
                                    onIncrement = viewModel::incrementTasbih,
                                    onReset = viewModel::resetTasbih
                                )
                            }
                        }

                        if (useNavigationRail) {
                            AudioMiniPlayerBar(
                                audioState = audioState,
                                onTogglePlayPause = viewModel::toggleAudioPlayPause,
                                onPrevious = viewModel::skipPreviousAudio,
                                onNext = viewModel::skipNextAudio,
                                onClose = viewModel::stopAudio
                            )
                        }
                    }
                }
            }

            if (showSettingsSheet) {
                ReadingSettingsSheet(
                    preferences = preferences,
                    onDismiss = { showSettingsSheet = false },
                    onFontSizeChange = viewModel::setArabicFontSize,
                    onShowLatinChange = viewModel::setShowLatin,
                    onShowTranslationChange = viewModel::setShowTranslation,
                    onKeepScreenOnChange = viewModel::setKeepScreenOn,
                    onThemeModeChange = viewModel::setThemeMode,
                    onQariChange = viewModel::setQariOption,
                    onAudioSpeedChange = viewModel::setAudioSpeed,
                    onToggleFocusMode = viewModel::toggleArabicOnlyFocus
                )
            }
        }
    }
}
