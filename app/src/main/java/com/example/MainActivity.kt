package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.core.view.WindowCompat
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ContentCategory
import com.example.data.model.LibraryItem
import com.example.data.model.ThemeMode
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.i18n.NoorStrings
import com.example.i18n.stringsFor
import com.example.ui.screens.CycleScreen
import com.example.ui.screens.DhikrScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryReaderSheet
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.theme.AndalusianSage
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ParchmentBackground
import com.example.ui.theme.SakinaTheme
import com.example.ui.theme.TerracottaRose
import com.example.ui.viewmodel.SakinaViewModel

private enum class SakinaTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    PRAYER(Icons.Rounded.Schedule, Icons.Outlined.Schedule, "nav_prayer"),
    DHIKR(Icons.Rounded.TouchApp, Icons.Outlined.TouchApp, "nav_dhikr"),
    LIBRARY(Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_library"),
    CYCLE(Icons.Rounded.Spa, Icons.Outlined.Spa, "nav_cycle");

    fun label(s: NoorStrings): String = when (this) {
        HOME -> s.navHome
        PRAYER -> s.navPrayer
        DHIKR -> s.navDhikr
        LIBRARY -> s.navLibrary
        CYCLE -> s.navCycle
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: SakinaViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (state.preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !darkTheme
                    controller.isAppearanceLightNavigationBars = !darkTheme
                }
            }
            val localizedStrings = stringsFor(state.preferences.language)

            CompositionLocalProvider(LocalNoorStrings provides localizedStrings) {
                SakinaTheme(darkTheme = darkTheme) {
                    SakinaApp(viewModel = vm, isDarkTheme = darkTheme)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SakinaApp(viewModel: SakinaViewModel, isDarkTheme: Boolean) {
    val s = LocalNoorStrings.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(SakinaTab.HOME) }
    var readerItem by remember { mutableStateOf<LibraryItem?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = currentTab != SakinaTab.HOME) {
        currentTab = SakinaTab.HOME
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp
                    ) {
                        SakinaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = tab.label(s)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.tag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(text = label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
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
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Spacer(Modifier.height(16.dp))
                        SakinaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = tab.label(s)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.tag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                        label = "tab_content"
                    ) { tab ->
                        when (tab) {
                            SakinaTab.HOME -> HomeScreen(
                                state = state,
                                onTogglePrayer = viewModel::togglePrayerCompleted,
                                onToggleMenstruation = viewModel::toggleTodayMenstruation,
                                onOpenPrayerTab = { currentTab = SakinaTab.PRAYER },
                                onOpenDhikrTab = { currentTab = SakinaTab.DHIKR },
                                onOpenLibraryTab = { currentTab = SakinaTab.LIBRARY },
                                onOpenCycleTab = { currentTab = SakinaTab.CYCLE },
                                onOpenItem = { readerItem = it },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenSettings = { showSettings = true },
                                onSelectLanguage = viewModel::setLanguage,
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = {
                                    viewModel.setThemeMode(
                                        if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                                    )
                                }
                            )
                            SakinaTab.PRAYER -> PrayerScreen(
                                state = state,
                                onTogglePrayer = viewModel::togglePrayerCompleted,
                                onToggleMenstruation = viewModel::toggleTodayMenstruation,
                                onToggleReminder = viewModel::setReminderEnabled,
                                onDetectGps = viewModel::detectLocationByGps,
                                onSelectCity = viewModel::selectCity,
                                onSelectMethod = viewModel::setCalculationMethod,
                                onSelectAsr = viewModel::setAsrMethod,
                                onSelectHighLat = viewModel::setHighLatitudeRule
                            )
                            SakinaTab.DHIKR -> DhikrScreen(
                                state = state,
                                onSelectPreset = viewModel::selectDhikrPreset,
                                onSetTarget = viewModel::setTasbihTarget,
                                onIncrement = viewModel::incrementTasbih,
                                onReset = viewModel::resetTasbih,
                                onOpenDua = { readerItem = it }
                            )
                            SakinaTab.LIBRARY -> LibraryScreen(
                                state = state,
                                onSelectType = viewModel::setLibraryType,
                                onSelectCategory = viewModel::setLibraryCategory,
                                onSearchQueryChange = viewModel::setLibrarySearchQuery,
                                onToggleBookmarksOnly = viewModel::setShowBookmarksOnly,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenItem = { readerItem = it }
                            )
                            SakinaTab.CYCLE -> CycleScreen(
                                state = state,
                                onToggleMenstruationDate = viewModel::toggleMenstruationForDate,
                                onToggleFastingDate = viewModel::toggleFastingForDate,
                                onSaveNote = viewModel::updateNoteForDate,
                                onAdjustQadaFasts = viewModel::adjustQadaFasts,
                                onAdjustQadaPrayers = viewModel::adjustQadaPrayers,
                                onOpenHaidReading = {
                                    viewModel.setLibraryType(null)
                                    viewModel.setLibraryCategory(ContentCategory.HAID)
                                    currentTab = SakinaTab.LIBRARY
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val openItem = readerItem
    if (openItem != null) {
        LibraryReaderSheet(
            item = openItem,
            isBookmarked = state.bookmarkedIds.contains(openItem.id),
            onToggleBookmark = { viewModel.toggleBookmark(openItem.id) },
            onDismiss = { readerItem = null }
        )
    }

    if (showSettings) {
        ModalBottomSheet(
            onDismissRequest = { showSettings = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Language selector (RU / TR / EN)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.languageTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = state.preferences.language == lang,
                                onClick = { viewModel.setLanguage(lang) },
                                label = { Text(lang.nativeName) },
                                modifier = Modifier.testTag("lang_chip_${lang.code}")
                            )
                        }
                    }
                }

                // Theme selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.appearanceTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = state.preferences.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(s.themeTitle(mode)) }
                            )
                        }
                    }
                }

                // Real Noor Launcher Icon & Color Palette Preview Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text(
                                text = s.iconPreviewTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = s.iconPreviewSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconShapePreview(shape = RoundedCornerShape(18.dp), label = s.iconSquircle)
                            IconShapePreview(shape = CircleShape, label = s.iconCircle)
                            IconShapePreview(shape = RoundedCornerShape(10.dp), label = s.iconRounded)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PaletteDot(AndalusianSage)
                            PaletteDot(ParchmentBackground, hasBorder = true)
                            PaletteDot(TerracottaRose)
                            PaletteDot(AntiqueGold)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = s.paletteTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                SettingsStepperRow(
                    title = s.cycleLenTitle,
                    value = s.daysUnit(state.preferences.averageCycleLength),
                    onDecrease = { viewModel.setCycleLength(state.preferences.averageCycleLength - 1) },
                    onIncrease = { viewModel.setCycleLength(state.preferences.averageCycleLength + 1) }
                )

                SettingsStepperRow(
                    title = s.periodLenTitle,
                    value = s.daysUnit(state.preferences.averagePeriodLength),
                    onDecrease = { viewModel.setPeriodLength(state.preferences.averagePeriodLength - 1) },
                    onIncrease = { viewModel.setPeriodLength(state.preferences.averagePeriodLength + 1) }
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = s.privacyNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IconShapePreview(shape: Shape, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = label,
            modifier = Modifier
                .size(58.dp)
                .clip(shape),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Noor",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PaletteDot(color: Color, hasBorder: Boolean = false) {
    Surface(
        modifier = Modifier.size(20.dp),
        shape = CircleShape,
        color = color,
        border = if (hasBorder) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null
    ) {}
}

@Composable
private fun SettingsStepperRow(
    title: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDecrease) {
                Icon(Icons.Rounded.Remove, contentDescription = "−")
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(64.dp),
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onIncrease) {
                Icon(Icons.Rounded.Add, contentDescription = "+")
            }
        }
    }
}
