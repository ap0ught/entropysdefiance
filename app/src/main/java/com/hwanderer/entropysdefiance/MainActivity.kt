// Copyright (c) 2024 Jonas Freiburghaus
// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0

package com.hwanderer.entropysdefiance

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hwanderer.entropysdefiance.ui.theme.EntropysDefianceTheme
import com.hwanderer.entropysdefiance.model.TimeHorizon
import com.hwanderer.entropysdefiance.ui.components.TaskList
import com.hwanderer.entropysdefiance.ui.components.AddTaskScreen
import com.hwanderer.entropysdefiance.ui.components.AppDrawer
import com.hwanderer.entropysdefiance.ui.components.DrawerTransition
import com.hwanderer.entropysdefiance.ui.components.detectDrawerSwipe
import com.hwanderer.entropysdefiance.ui.components.rememberDrawerNestedScrollConnection
import com.hwanderer.entropysdefiance.ui.components.rememberDrawerSwipeState
import com.hwanderer.entropysdefiance.ui.components.CalendarAgendaWidget
import com.hwanderer.entropysdefiance.ui.components.CalendarSelectionDialog
import com.hwanderer.entropysdefiance.ui.components.SettingsDialog
import com.hwanderer.entropysdefiance.ui.components.CalendarSettingsScreen
import com.hwanderer.entropysdefiance.ui.components.AppearanceSettingsScreen
import com.hwanderer.entropysdefiance.ui.components.FreeTimeSettingsScreen
import com.hwanderer.entropysdefiance.ui.components.FileSyncSettingsScreen
import com.hwanderer.entropysdefiance.ui.components.HiddenAppsSettingsScreen
import com.hwanderer.entropysdefiance.ui.components.ZenModeSettingsScreen
import com.hwanderer.entropysdefiance.ui.components.PermissionsSettingsScreen
import com.hwanderer.entropysdefiance.ui.components.BackupSettingsScreen
import com.hwanderer.entropysdefiance.ui.components.TimeHorizonProgressBar
import com.hwanderer.entropysdefiance.ui.components.safeTopInsets
import com.hwanderer.entropysdefiance.viewmodel.TaskViewModel
import com.hwanderer.entropysdefiance.viewmodel.LauncherViewModel
import com.hwanderer.entropysdefiance.viewmodel.SettingsViewModel
import com.hwanderer.entropysdefiance.utils.launchSafe
import com.hwanderer.entropysdefiance.data.CalendarEventProvider
import com.hwanderer.entropysdefiance.model.CalendarEvent
import androidx.compose.ui.input.pointer.pointerInteropFilter
import android.view.MotionEvent
import android.app.Application
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.ExperimentalComposeUiApi
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.hwanderer.entropysdefiance.data.BackupRepository
import com.hwanderer.entropysdefiance.utils.ZenModeManager
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import android.util.Log
import com.hwanderer.entropysdefiance.viewmodel.CalendarViewModel
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.flow.take
import androidx.core.app.ActivityCompat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import android.provider.CalendarContract
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import com.hwanderer.entropysdefiance.ui.theme.*
import com.hwanderer.entropysdefiance.ui.components.ColorPaletteSelectionDialog
import com.hwanderer.entropysdefiance.model.AppSettings
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import com.hwanderer.entropysdefiance.ui.components.AlignmentScreen
import com.hwanderer.entropysdefiance.ui.components.StatisticsScreen
import com.hwanderer.entropysdefiance.ui.components.ZenModeScreen
import com.hwanderer.entropysdefiance.ui.components.ZenModeDurationDialog
import com.hwanderer.entropysdefiance.viewmodel.AlignmentViewModel
import com.hwanderer.entropysdefiance.viewmodel.ZenModeViewModel
import com.hwanderer.entropysdefiance.viewmodel.TutorialViewModel
import com.hwanderer.entropysdefiance.ui.components.WelcomeScreen
import com.hwanderer.entropysdefiance.utils.buildDefaultLauncherIntent
import com.hwanderer.entropysdefiance.utils.isAppDefaultLauncher
import com.hwanderer.entropysdefiance.ui.components.StorageSetupScreen
import androidx.compose.ui.graphics.lerp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        // Bar *visibility* is driven by the fullscreen setting below, once settings have
        // loaded; only the appearance is fixed here.
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        
        val viewModelFactory = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        
        setContent {
            val context = LocalContext.current
            // Get settings from the ViewModel
            val settingsViewModel: SettingsViewModel = viewModel(factory = viewModelFactory)
            val appSettings by settingsViewModel.settings.collectAsState(AppSettings())

            // Fullscreen mode. Only the status bar is hidden — hiding the navigation bar
            // as well would put the drawer's swipe-up in a fight with the system's
            // transient-bar gesture at the same screen edge.
            //
            // BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE is what keeps notifications reachable:
            // a swipe from the top edge brings the bar back temporarily, and the shade
            // opens from there. That is why this does not reach for
            // StatusBarManager.expandNotificationsPanel() by reflection the way some
            // launchers do — a hidden API that may simply be blocked is a poor trade for a
            // gesture the platform already supports.
            val view = LocalView.current
            LaunchedEffect(appSettings.fullscreenMode) {
                val activityWindow = (view.context as? android.app.Activity)?.window
                    ?: return@LaunchedEffect
                WindowCompat.getInsetsController(activityWindow, view).apply {
                    if (appSettings.fullscreenMode) {
                        systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        hide(WindowInsetsCompat.Type.statusBars())
                    } else {
                        show(WindowInsetsCompat.Type.statusBars())
                    }
                }
            }

            // Resolve the accent palette: a preset name, a "#RRGGBB" custom color, or the
            // Material You system accent.
            val selectedColorPalette = remember(appSettings.colorTheme) {
                resolveColorPalette(appSettings.colorTheme, context)
            }
            
            EntropysDefianceTheme(
                colorPalette = selectedColorPalette
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Create all required ViewModels
                    val taskViewModel: TaskViewModel = viewModel(factory = viewModelFactory)
                    val launcherViewModel: LauncherViewModel = viewModel(factory = viewModelFactory)
                    val calendarViewModel: CalendarViewModel = viewModel(factory = viewModelFactory)
                    val zenModeViewModel: ZenModeViewModel = viewModel(factory = viewModelFactory)
                    val tutorialViewModel: TutorialViewModel = viewModel(factory = viewModelFactory)

                    // Set TaskViewModel in ZenModeViewModel for task completion
                    LaunchedEffect(Unit) {
                        zenModeViewModel.setTaskViewModel(taskViewModel)
                    }

                    // Use the TaskApp composable with Calendar integration
                    TaskApp(
                        taskViewModel = taskViewModel,
                        launcherViewModel = launcherViewModel,
                        calendarViewModel = calendarViewModel,
                        settingsViewModel = settingsViewModel,
                        viewModelFactory = viewModelFactory,
                        zenModeViewModel = zenModeViewModel,
                        tutorialViewModel = tutorialViewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
fun TaskApp(
    taskViewModel: TaskViewModel,
    launcherViewModel: LauncherViewModel,
    calendarViewModel: CalendarViewModel,
    settingsViewModel: SettingsViewModel,
    viewModelFactory: ViewModelProvider.AndroidViewModelFactory,
    zenModeViewModel: ZenModeViewModel,
    tutorialViewModel: TutorialViewModel
) {
    var showAddScreen by remember { mutableStateOf(false) }
    val tasks by taskViewModel.tasks.collectAsStateWithLifecycle(initialValue = emptyList())
    val apps by launcherViewModel.apps.collectAsStateWithLifecycle(initialValue = emptyList())
    var isPeeking by remember { mutableStateOf(false) }
    
    // FAB expanded state
    var isFabExpanded by remember { mutableStateOf(false) }
    
    // Create AlignmentViewModel
    val alignmentViewModel: AlignmentViewModel = viewModel()
    val isAlignmentActive by alignmentViewModel.isAlignmentActive.collectAsState()
    val currentAlignmentHorizon by alignmentViewModel.currentAlignmentHorizon.collectAsState()
    
    // Get ZenModeViewModel state
    val zenModeState by zenModeViewModel.zenModeState.collectAsState()
    val showZenDurationDialog by zenModeViewModel.showDurationDialog.collectAsState()
    val selectedTask by zenModeViewModel.selectedTask.collectAsState()
    
    // Get calendar events from the ViewModel
    val calendarEvents by calendarViewModel.events.collectAsState()
    val isCalendarLoading by calendarViewModel.isLoading.collectAsState()
    
    // Calendar permission state
    val hasCalendarPermission by calendarViewModel.hasCalendarPermission
    
    // Track whether settings have been loaded
    var settingsLoaded by remember { mutableStateOf(false) }
    
    // Backup repository
    val context = LocalContext.current
    
    // Permission launcher for calendar
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ ->
            calendarViewModel.updatePermissionState()
        }
    )
    

    val backupRepository = remember { BackupRepository(context) }
    val zenModeManager = remember { ZenModeManager(context) }
    val coroutineScope = rememberCoroutineScope()

    // The app drawer is a continuous transition, not a boolean flip: `drawerSwipe.progress`
    // runs 0f (home) to 1f (drawer), so a half-finished swipe shows a half-open drawer and
    // can be abandoned. It is driven either by the dedicated swipe zones (Layer 1) or, once
    // the list under the finger has no scroll left to give, by the nested-scroll gate
    // (Layer 2). See ui/components/AppDrawerSwipe.kt.
    val drawerSwipe = rememberDrawerSwipeState(coroutineScope)
    val drawerNestedScroll = rememberDrawerNestedScrollConnection(drawerSwipe)
    // The home screen stays composed underneath the drawer (it has to, to be dragged over),
    // so its gesture handlers must stand down while the drawer is showing — otherwise a tap
    // on empty drawer space reaches double-tap-for-dialer. These are runtime guards rather
    // than pointerInput keys on purpose: changing a key restarts the modifier, which would
    // cancel the in-flight drag that is opening the drawer.
    
    // File picker launchers for CSV export/import
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
        onResult = { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    try {
                        // Export current tasks to CSV
                        val settings = settingsViewModel.settings.first()
                        val filePath = settings.taskFilePath
                        if (filePath.isEmpty()) {
                            Toast.makeText(context, "No task file configured", Toast.LENGTH_LONG).show()
                            return@launch
                        }
                        
                        val fileRepo = com.hwanderer.entropysdefiance.data.TaskFileRepository(context)
                        val readResult = fileRepo.readTasksFromFile(filePath)
                        if (readResult !is com.hwanderer.entropysdefiance.data.TaskReadResult.Success) {
                            Toast.makeText(context, "Could not read tasks to export", Toast.LENGTH_LONG).show()
                            return@launch
                        }
                        val allTasks = readResult.tasks

                        val parcelFileDescriptor = context.contentResolver.openFileDescriptor(uri, "w")
                        if (parcelFileDescriptor != null) {
                            backupRepository.exportTasksToCsv(allTasks, parcelFileDescriptor)
                            parcelFileDescriptor.close()
                            Toast.makeText(context, "Tasks exported successfully", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    )
    
    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                coroutineScope.launch {
                    try {
                        val inputStream = context.contentResolver.openInputStream(uri)
                        if (inputStream != null) {
                            val importedTasks = backupRepository.importTasksFromCsv(inputStream)
                            inputStream.close()
                            
                            // Import tasks into the file-based system
                            val result = taskViewModel.importTasksFromCsv(importedTasks)
                            result.fold(
                                onSuccess = { count ->
                                    Toast.makeText(context, "Successfully imported $count tasks", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { error ->
                                    Toast.makeText(context, "Import failed: ${error.message}", Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    )
    
    // Prompt to become the default launcher after onboarding — many OEMs (e.g. Samsung
    // One UI) never ask on their own, leaving the app installed but never used as Home.
    val defaultLauncherRequest = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { /* Status is re-derived from the system on next read; nothing to do here. */ }

    // Folder picker for setting up file sync
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
        onResult = { uri ->
            if (uri != null) {
                try {
                    // Take persistable URI permission for long-term access
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                    
                    // Create tasks.json file in the selected folder
                    val docTree = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, uri)
                    if (docTree != null && docTree.canWrite()) {
                        // Check if tasks.json already exists
                        var tasksFile = docTree.findFile("tasks.json")
                        
                        if (tasksFile == null) {
                            // Create new tasks.json file
                            tasksFile = docTree.createFile("application/json", "tasks.json")
                            if (tasksFile != null) {
                                try {
                                    context.contentResolver.openOutputStream(tasksFile.uri)?.use { os ->
                                        os.write("""{"version":1,"tasks":[]}""".toByteArray(Charsets.UTF_8))
                                    }
                                } catch (e: Exception) {
                                    Log.e("MainActivity", "Error initializing tasks.json content", e)
                                }
                            }
                        }
                        
                        if (tasksFile != null) {
                            // Update the file path with the URI of tasks.json
                            taskViewModel.updateFilePath(tasksFile.uri.toString())
                            Toast.makeText(context, "File sync configured successfully", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Failed to create tasks.json file", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(context, "Cannot write to selected folder", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Setup failed: ${e.message}", Toast.LENGTH_LONG).show()
                    Log.e("MainActivity", "Error setting up file sync", e)
                }
            }
        }
    )
    
    // Initialize calendar events when the app starts
    // Check and update deadline task horizons on app startup (only if it's a new day)
    LaunchedEffect(Unit) {
        taskViewModel.checkAndUpdateDeadlineTaskHorizons()
        taskViewModel.checkForExternalFileChanges()
    }
    
    // Combined lifecycle observer: check deadline task horizons and refresh calendar events when app comes to foreground
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Check and update deadline task horizons when app comes to foreground (in case app was in background at midnight)
                taskViewModel.checkAndUpdateDeadlineTaskHorizons()
                // Check for external file changes when app comes to foreground
                taskViewModel.checkForExternalFileChanges()
                // Refresh calendar events when app comes to foreground
                calendarViewModel.loadEvents()
                // Refresh app list (picks up newly pinned shortcuts)
                launcherViewModel.refreshApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    LaunchedEffect(Unit) {
        // Wait for settings to be loaded first - collect only the first item
        settingsViewModel.settings.take(1).collect { _ ->
            settingsLoaded = true
            // Check calendar permission and request if needed
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_CALENDAR
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                calendarPermissionLauncher.launchSafe(Manifest.permission.READ_CALENDAR)
            } else {
                calendarViewModel.initialize()
            }
        }
    }
    
    // Calendar selection related state
    val availableCalendars by calendarViewModel.availableCalendars.collectAsState()
    
    // Settings related state
    val appSettings by settingsViewModel.settings.collectAsState()
    val showSettingsDialog by settingsViewModel.showSettingsDialog.collectAsState()
    val showCalendarSelection by settingsViewModel.showCalendarSelection.collectAsState()
    val showColorPaletteSelection by settingsViewModel.showColorPaletteSelection.collectAsState()

    val showStatisticsScreen by settingsViewModel.showStatisticsScreen.collectAsState()
    val showCalendarSettings by settingsViewModel.showCalendarSettings.collectAsState()
    val showAppearanceSettings by settingsViewModel.showAppearanceSettings.collectAsState()
    val showFreeTimeSettings by settingsViewModel.showFreeTimeSettings.collectAsState()
    val showFileSyncSettings by settingsViewModel.showFileSyncSettings.collectAsState()
    val showPermissionsSettings by settingsViewModel.showPermissionsSettings.collectAsState()
    val showHiddenAppsSettings by settingsViewModel.showHiddenAppsSettings.collectAsState()
    val showZenModeSettings by settingsViewModel.showZenModeSettings.collectAsState()
    val hiddenApps by launcherViewModel.hiddenApps.collectAsStateWithLifecycle(initialValue = emptyList())
    val showBackupSettings by settingsViewModel.showBackupSettings.collectAsState()
    val showCalculationCalendarSelection by settingsViewModel.showCalculationCalendarSelection.collectAsState()

    val currentTimeHorizon = remember(tasks) {
        TimeHorizon.entries.firstOrNull { horizon ->
            tasks.any { it.timeHorizon == horizon }
        } ?: TimeHorizon.Today
    }

    val nextTimeHorizon = remember(currentTimeHorizon) {
        val horizons = TimeHorizon.entries
        val nextIndex = (currentTimeHorizon.ordinal + 1).coerceAtMost(horizons.size - 1)
        horizons[nextIndex]
    }

    val displayedTimeHorizon = if (isPeeking) nextTimeHorizon else currentTimeHorizon

    // Carries *why* the horizon changed, not just that it did: a peek dissolves in place,
    // a real advance is given weight. See horizonTransition.
    val horizonView = HorizonView(displayedTimeHorizon, isPeeking)

    // Leaving a peek looks identical to an advance if you only inspect the current values —
    // both end with isPeek false — so the previous view has to be kept to tell them apart.
    // Read before the SideEffect writes it, so this still holds the outgoing state.
    val previousHorizonView = remember { mutableStateOf(horizonView) }
    val isPeekHorizonChange = previousHorizonView.value.isPeek || horizonView.isPeek
    SideEffect { previousHorizonView.value = horizonView }
    
    // Update calendar view model with DISPLAYED time horizon for free time calculation
    // This ensures the calculation updates when peeking into the next horizon
    LaunchedEffect(displayedTimeHorizon) {
        calendarViewModel.updateTimeHorizon(displayedTimeHorizon)
    }

    val isWelcomeVisible by tutorialViewModel.isWelcomeVisible.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            // The drawer travels the full height of this container; the swipe maths needs it in px.
            .onSizeChanged { drawerSwipe.sheetHeightPx = it.height.toFloat() }
    ) {
        // Dark scrim overlay - bottom layer (visual dimming, doesn't block touches)
        if (!zenModeState.isActive) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black.copy(alpha = appSettings.wallpaperDim)
            ) {}
        }
        
        // Main app content (bottom layer)
        // One motion system for every full-screen state. Which screen is showing was
        // already decided by these flags; naming it lets the transition between any two
        // carry the meaning the interaction already has — see ScreenTransitions.kt.
        val currentScreen = when {
            showAddScreen -> AppScreen.AddTask
            showSettingsDialog -> AppScreen.Settings
            showCalendarSelection -> AppScreen.CalendarSelection
            showColorPaletteSelection -> AppScreen.ColorPaletteSelection
            showStatisticsScreen -> AppScreen.Statistics
            showCalendarSettings -> AppScreen.CalendarSettings
            showAppearanceSettings -> AppScreen.AppearanceSettings
            showFreeTimeSettings -> AppScreen.FreeTimeSettings
            showFileSyncSettings -> AppScreen.FileSyncSettings
            showPermissionsSettings -> AppScreen.PermissionsSettings
            showHiddenAppsSettings -> AppScreen.HiddenAppsSettings
            showZenModeSettings -> AppScreen.ZenModeSettings
            showBackupSettings -> AppScreen.BackupSettings
            showCalculationCalendarSelection -> AppScreen.CalculationCalendarSelection
            zenModeState.isActive -> AppScreen.ZenMode
            showZenDurationDialog -> AppScreen.ZenDurationDialog
            isAlignmentActive -> AppScreen.Alignment
            else -> AppScreen.Home
        }

        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = { screenTransition(initialState, targetState) },
            modifier = Modifier.fillMaxSize(),
            label = "screen"
        ) { screen ->
        // Render from `screen`, never from the flags above: while the transition runs the
        // outgoing content is still composed and must keep showing what it was.
        when (screen) {
        AppScreen.AddTask -> {
            // System back should return to the home screen, like every other
            // full-screen view here.
            BackHandler {
                showAddScreen = false
            }

            // Show the AddTaskScreen on top of the overlay
            AddTaskScreen(
                onAddTask = { title, timeHorizon ->
                    taskViewModel.addTask(title, timeHorizon)
                    showAddScreen = false
                },
                onAddDeadlineTask = { title, deadline, daysNeeded ->
                    taskViewModel.addDeadlineTask(title, deadline, daysNeeded)
                    showAddScreen = false
                },
                onDismiss = { showAddScreen = false }
            )
        }
        AppScreen.Settings -> {
            // Handle back press for settings dialog
            BackHandler {
                settingsViewModel.hideSettingsDialog()
            }
            
            // Show settings as a full screen replacement for main content
            SettingsDialog(
                appSettings = appSettings,
                onDismiss = { settingsViewModel.hideSettingsDialog() },
                onCalendarSettingsClick = { settingsViewModel.showCalendarSettings() },
                onAppearanceSettingsClick = { settingsViewModel.showAppearanceSettings() },
                onFreeTimeSettingsClick = { settingsViewModel.showFreeTimeSettings() },
                onFileSyncSettingsClick = { settingsViewModel.showFileSyncSettings() },
                onPermissionsSettingsClick = { settingsViewModel.showPermissionsSettings() },
                onHiddenAppsSettingsClick = { settingsViewModel.showHiddenAppsSettings() },
                onBackupSettingsClick = { settingsViewModel.showBackupSettings() },
                onStatisticsClick = { settingsViewModel.showStatisticsScreen() },
                onStartTutorial = {
                    settingsViewModel.hideSettingsDialog()
                    tutorialViewModel.startTutorial()
                },
                onToggleLeftHanded = { settingsViewModel.toggleLeftHanded() },
                onZenModeSettingsClick = { settingsViewModel.showZenModeSettings() }
            )
        }
        AppScreen.CalendarSelection -> {
            // Handle back press for calendar selection
            BackHandler {
                settingsViewModel.hideCalendarSelection()
            }
            
            // Show calendar selection as a full screen replacement for main content
            CalendarSelectionDialog(
                availableCalendars = availableCalendars,
                onCalendarToggle = { calendarId ->
                    calendarViewModel.toggleCalendarSelection(calendarId)
                },
                onDismiss = {
                    settingsViewModel.hideCalendarSelection()
                },
                onSelectAll = {
                    calendarViewModel.selectAllCalendars()
                },
                onSelectNone = {
                    calendarViewModel.deselectAllCalendars()
                }
            )
        }
        AppScreen.ColorPaletteSelection -> {
            // Handle back press for color palette selection
            BackHandler {
                settingsViewModel.hideColorPaletteSelection()
            }
            
            // Show color palette selection
            ColorPaletteSelectionDialog(
                currentColorTheme = appSettings.colorTheme,
                onColorSelect = { colorTheme ->
                    settingsViewModel.updateColorTheme(colorTheme)
                    settingsViewModel.hideColorPaletteSelection()
                },
                onDismiss = {
                    settingsViewModel.hideColorPaletteSelection()
                }
            )
        }
        AppScreen.Statistics -> {
            // Handle back press for statistics screen
            BackHandler {
                settingsViewModel.hideStatisticsScreen()
            }
            
            // Show statistics screen
            StatisticsScreen(
                onBackClick = { settingsViewModel.hideStatisticsScreen() }
            )
        }
        AppScreen.CalendarSettings -> {
            // Handle back press for calendar settings
            BackHandler {
                settingsViewModel.hideCalendarSettings()
            }
            
            // Show calendar settings screen
            CalendarSettingsScreen(
                appSettings = appSettings,
                onBack = { settingsViewModel.hideCalendarSettings() },
                onToggleCalendarWidget = { settingsViewModel.toggleCalendarWidget() },
                onCalendarDaysChange = { days -> 
                    settingsViewModel.updateCalendarDaysToShow(days)
                    // Reload calendar events with new days setting
                    calendarViewModel.loadEvents(days)
                },
                onCalendarSelectionClick = { settingsViewModel.showCalendarSelection() }
            )
        }
        AppScreen.AppearanceSettings -> {
            // Handle back press for appearance settings
            BackHandler {
                settingsViewModel.hideAppearanceSettings()
            }
            
            // Show appearance settings screen
            AppearanceSettingsScreen(
                appSettings = appSettings,
                onBack = { settingsViewModel.hideAppearanceSettings() },
                onColorPaletteClick = { settingsViewModel.showColorPaletteSelection() },
                onToggleFullscreen = { settingsViewModel.toggleFullscreenMode() },
                onWallpaperDimChange = { settingsViewModel.updateWallpaperDim(it) }
            )
        }
        AppScreen.FreeTimeSettings -> {
            // Handle back press for free time settings
            BackHandler {
                settingsViewModel.hideFreeTimeSettings()
            }
            
            // Show free time settings screen
            FreeTimeSettingsScreen(
                appSettings = appSettings,
                onBack = { settingsViewModel.hideFreeTimeSettings() },
                onProductivityRatioChange = { ratio ->
                    settingsViewModel.updateProductivityRatio(ratio)
                },
                onCalculationCalendarSelectionClick = { 
                    settingsViewModel.showCalculationCalendarSelection()
                }
            )
        }
        AppScreen.FileSyncSettings -> {
            // Handle back press for file sync settings
            BackHandler {
                settingsViewModel.hideFileSyncSettings()
            }
            
            // Show file sync settings screen
            FileSyncSettingsScreen(
                appSettings = appSettings,
                onBack = { settingsViewModel.hideFileSyncSettings() },
                onUpdateFilePath = { path ->
                    taskViewModel.updateFilePath(path)
                },
                onSetupFileSync = {
                    folderPickerLauncher.launchSafe(
                        input = null,
                        context = context,
                        errorMessage = "No file manager or folder picker app found on this device."
                    )
                },
                onSyncFromFile = {
                    taskViewModel.syncFromFile()
                },
                onSyncToFile = {
                    taskViewModel.syncToFile()
                }
            )
        }
        AppScreen.PermissionsSettings -> {
            // Handle back press for permissions settings
            BackHandler {
                settingsViewModel.hidePermissionsSettings()
            }

            // Show permissions settings screen
            PermissionsSettingsScreen(
                onBack = { settingsViewModel.hidePermissionsSettings() }
            )
        }
        AppScreen.ZenModeSettings -> {
            BackHandler {
                settingsViewModel.hideZenModeSettings()
            }

            ZenModeSettingsScreen(
                appSettings = appSettings,
                onToggleDndInZenMode = {
                    // Turning it on is useless without "Do Not Disturb access", and that can
                    // only be granted from system settings — so take the user straight there
                    // rather than letting the toggle silently do nothing later.
                    val enabling = !appSettings.enableDndInZenMode
                    settingsViewModel.toggleDndInZenMode()
                    if (enabling && !zenModeManager.isDndAccessGranted()) {
                        runCatching { context.startActivity(zenModeManager.dndAccessSettingsIntent()) }
                    }
                },
                onToggleDndTotalSilence = { settingsViewModel.toggleDndTotalSilence() },
                onBack = { settingsViewModel.hideZenModeSettings() }
            )
        }
        AppScreen.HiddenAppsSettings -> {
            BackHandler {
                settingsViewModel.hideHiddenAppsSettings()
            }

            HiddenAppsSettingsScreen(
                hiddenApps = hiddenApps,
                onUnhide = { app -> launcherViewModel.setAppHidden(app, hidden = false) },
                onBack = { settingsViewModel.hideHiddenAppsSettings() }
            )
        }
        AppScreen.BackupSettings -> {
            // Handle back press for backup settings
            BackHandler {
                settingsViewModel.hideBackupSettings()
            }

            // Show backup settings screen
            BackupSettingsScreen(
                appSettings = appSettings,
                onBack = { settingsViewModel.hideBackupSettings() },
                onExportClick = {
                    exportCsvLauncher.launchSafe(
                        input = "tasks_backup.csv",
                        context = context,
                        errorMessage = "No document app available on this device to handle file creation."
                    )
                },
                onImportClick = {
                    // OpenDocument accepts an array of MIME types
                    importCsvLauncher.launchSafe(
                        input = arrayOf("text/csv", "text/comma-separated-values", "application/csv", "*/*"),
                        context = context,
                        errorMessage = "No file manager or document picker app available on this device."
                    )
                }
            )
        }
        AppScreen.CalculationCalendarSelection -> {
            // Handle back press for calculation calendar selection
            BackHandler {
                settingsViewModel.hideCalculationCalendarSelection()
            }
            
            // Map calendars with calculation selection state
            val calendarsWithCalculationSelection = availableCalendars.map { calendar ->
                calendar.copy(selected = calendar.id in appSettings.calculationCalendarIds)
            }
            
            // Show calculation calendar selection (reuse CalendarSelectionDialog)
            CalendarSelectionDialog(
                availableCalendars = calendarsWithCalculationSelection,
                onCalendarToggle = { calendarId ->
                    // Toggle in calculation calendar IDs
                    val currentIds = appSettings.calculationCalendarIds.toMutableSet()
                    if (calendarId in currentIds) {
                        currentIds.remove(calendarId)
                    } else {
                        currentIds.add(calendarId)
                    }
                    settingsViewModel.updateCalculationCalendarIds(currentIds)
                },
                onDismiss = {
                    settingsViewModel.hideCalculationCalendarSelection()
                },
                onSelectAll = {
                    val allIds = availableCalendars.map { it.id }.toSet()
                    settingsViewModel.updateCalculationCalendarIds(allIds)
                },
                onSelectNone = {
                    settingsViewModel.updateCalculationCalendarIds(emptySet())
                }
            )
        }
        AppScreen.ZenMode -> {
            // Handle back press for zen mode - prevent exiting
            BackHandler {
                // Do nothing - prevent user from exiting zen mode
            }
            
            // Show Zen Mode screen as full-screen surface (like settings dialog)
            ZenModeScreen(
                currentTask = zenModeState.currentTask,
                isActive = zenModeState.isActive,
                onCompleteTask = { _ ->
                    zenModeViewModel.completeCurrentTask()
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        AppScreen.ZenDurationDialog -> {
            // Show Zen Mode duration dialog
            ZenModeDurationDialog(
                onDurationSelected = { durationMinutes ->
                    zenModeViewModel.startZenMode(durationMinutes)
                },
                onDismiss = {
                    zenModeViewModel.hideDurationDialog()
                },
                selectedTask = selectedTask
            )
        }
        AppScreen.Alignment -> {
            // Show alignment screen when active
            AlignmentScreen(
                currentHorizon = currentAlignmentHorizon,
                tasks = tasks,
                onNext = { 
                    alignmentViewModel.moveToNextHorizon() 
                },
                onClose = { 
                    alignmentViewModel.cancelAlignment() 
                },
                onAddTask = { title, timeHorizon ->
                    taskViewModel.addTask(title, timeHorizon)
                },
                onAddDeadlineTask = { title, deadline, daysNeeded ->
                    taskViewModel.addDeadlineTask(title, deadline, daysNeeded)
                },
                onDeleteTask = { taskId ->
                    taskViewModel.deleteTask(taskId)
                },
                onMoveTask = { taskId, newTimeHorizon ->
                    taskViewModel.moveTask(taskId, newTimeHorizon)
                },
                onUpdateTask = { taskId, newTitle, timeHorizon ->
                    taskViewModel.updateTask(taskId, newTitle, timeHorizon)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        AppScreen.Home -> {
            // Home screen content
            Scaffold(
                modifier = Modifier.graphicsLayer {
                    val progress = drawerSwipe.progress
                    if (progress > 0f) {
                        translationY = DrawerTransition.homeTranslationY(progress, size.height)
                        alpha = DrawerTransition.homeAlpha(progress)
                    }
                },
                containerColor = Color.Transparent,
                floatingActionButtonPosition = if (appSettings.leftHanded) FabPosition.Start else FabPosition.End,
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                AnimatedContent(
                                    targetState = horizonView,
                                    transitionSpec = { horizonTransition(initialState, targetState) },
                                    label = "horizonTitle"
                                ) { view ->
                                val title = if (view.horizon == TimeHorizon.Today) {
                                    "Today | ${LocalDate.now().format(DateTimeFormatter.ofPattern("d. MMM."))}"
                                } else {
                                    view.horizon.title
                                }
                                    Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onTap = {
                                                    if (ContextCompat.checkSelfPermission(
                                                            context,
                                                            Manifest.permission.READ_CALENDAR
                                                        ) == PackageManager.PERMISSION_GRANTED
                                                    ) {
                                                        launcherViewModel.launchCalendarApp("org.fossify.calendar")
                                                    } else {
                                                        calendarViewModel.initialize()
                                                        Toast.makeText(
                                                            context,
                                                            "Calendar permission needed to open calendar app",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                },
                                                onLongPress = {
                                                    alignmentViewModel.startAlignment()
                                                }
                                            )
                                        },
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f)
                                    )
                                )
                                }
                            },
                            modifier = Modifier
                                .padding(top = 12.dp),
                            // Material's default here is `statusBars`, which collapses to zero
                            // in fullscreen mode and slid the title under the camera cutout.
                            windowInsets = safeTopInsets(),
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent,
                                scrolledContainerColor = Color.Transparent
                            )
                        )
                        
                        // Progress bar OUTSIDE of the TopAppBar for better visibility
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp, vertical = 2.dp)
                        ) {
                            // Use this simpler direct implementation that should work on all devices
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp) // Make it slimmer
                                    // Accent-tinted rather than flat white: this bar is the
                                    // app's central metaphor — time spent against a horizon —
                                    // and it should be rendered in the app's own colour.
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        shape = MaterialTheme.shapes.small
                                    )
                            ) {
                                // Animated so the bar sweeps between horizons rather than
                                // snapping — the jump was the most obvious tell that peek was
                                // a repaint rather than a view onto something else.
                                // Paced with whichever change is happening, so the bar is part
                                // of the advance's beat rather than finishing well before it.
                                val horizonProgress by animateFloatAsState(
                                    targetValue = calculateProgress(displayedTimeHorizon),
                                    animationSpec = if (isPeekHorizonChange) {
                                        Motion.quick()
                                    } else {
                                        Motion.emphasis()
                                    },
                                    label = "horizonProgress"
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(horizonProgress)
                                        .background(MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.small)
                                )
                            }
                        }
                        
                        // Free time metric display (Option 2 - below progress bar)
                        val freeTimeMetric by calendarViewModel.freeTimeMetric.collectAsState()
                        freeTimeMetric?.let { metric ->
                            // The figure is the point, so let colour carry it: accent while the
                            // horizon is mostly unclaimed, fading toward the background as it
                            // fills up. Measured as a fraction of the horizon rather than in
                            // hours, so it means the same thing for Today as for This Life.
                            val freeFraction = if (metric.totalHoursRemaining > 0.0) {
                                (metric.freeHours24h / metric.totalHoursRemaining)
                                    .coerceIn(0.0, 1.0)
                                    .toFloat()
                            } else {
                                0f
                            }
                            val freeTimeColor = lerp(
                                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
                                MaterialTheme.colorScheme.primary,
                                freeFraction
                            )
                            Text(
                                text = "${metric.productiveHoursAvailable.toInt()}h available",
                                style = MaterialTheme.typography.bodySmall,
                                color = freeTimeColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 32.dp, vertical = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                },
                floatingActionButton = {
                    MultiFunctionFAB(
                        expanded = isFabExpanded,
                        onExpandedChange = { isFabExpanded = it },
                        isPeeking = isPeeking,
                        onPeekingChange = { isPeeking = it },
                        onAddTask = {
                            isFabExpanded = false
                            showAddScreen = true
                        },
                        onAddCalendarEvent = {
                            isFabExpanded = false
                            // Open the "Add Event" dialog directly in the calendar app
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.READ_CALENDAR
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                // Create intent to open the "Add Event" dialog
                                val intent = Intent(Intent.ACTION_INSERT)
                                    .setData(CalendarContract.Events.CONTENT_URI)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // If it fails, fall back to just opening the calendar app
                                    Log.e("MainActivity", "Failed to open add event dialog", e)
                                    launcherViewModel.launchCalendarApp("org.fossify.calendar")
                                    Toast.makeText(
                                        context,
                                        "Couldn't open add event directly",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } else {
                                calendarViewModel.initialize()
                                Toast.makeText(
                                    context,
                                    "Calendar permission needed to add calendar events",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        // Layer 2 — the nested-scroll gate. The task list and the calendar
                        // agenda are both LazyColumns that legitimately want vertical drags,
                        // so the drawer never takes one outright: they scroll first, and only
                        // the delta they cannot consume opens the drawer. Standard
                        // sheet-over-content ordering, so it needs no explaining to users.
                        .nestedScroll(drawerNestedScroll)
                        // Add gesture detection to the main screen
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (!drawerSwipe.isVisible && appSettings.enableDoubleTapForDialer) {
                                        launcherViewModel.launchDialerApp()
                                    }
                                },
                                onLongPress = {
                                    if (!drawerSwipe.isVisible && !isAlignmentActive) {
                                        settingsViewModel.showSettingsDialog()
                                    }
                                },
                                onTap = {
                                    if (!drawerSwipe.isVisible && isFabExpanded) {
                                        isFabExpanded = false
                                    }
                                }
                            )
                        }
                ) {
                    // Create a Column to arrange our UI elements vertically
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // The list is the body of a peek, so it dissolves with the title
                        // rather than cutting. Height is computed per horizon inside the
                        // transition, so the container settles into its new size instead of
                        // snapping when the two horizons hold different numbers of tasks.
                        val availableScreenHeight = LocalConfiguration.current.screenHeightDp.dp
                        val maxTaskListHeight = availableScreenHeight * 0.45f // keep whitespace

                        AnimatedContent(
                            targetState = horizonView,
                            transitionSpec = { horizonTransition(initialState, targetState) },
                            label = "horizonTasks"
                        ) { view ->
                            val horizonTaskCount = tasks.count { it.timeHorizon == view.horizon }
                            // 28dp line + 20dp padding + 14dp gap per row, plus the list's own
                            // 32dp of vertical padding. Capped so the calendar keeps its room.
                            val taskListHeight = (62.dp * horizonTaskCount + 32.dp)
                                .coerceAtMost(maxTaskListHeight)

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(taskListHeight)
                            ) {
                                TaskList(
                                    modifier = Modifier.fillMaxSize(),
                                    timeHorizon = view.horizon,
                                    tasks = tasks,
                                    onCompleteTask = taskViewModel::completeTask,
                                    onMoveTask = taskViewModel::moveTask,
                                    onLongPressTask = { task ->
                                        zenModeViewModel.startZenModeDirectly(task)
                                    }
                                )
                            }
                        }
                        
                        // Add mandatory spacing between task list and calendar events
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Calendar section - only show if enabled in settings
                        if (appSettings.showCalendarWidget) {
                            // The calendar section takes remaining space with its own scrolling
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f) // Take remaining space
                            ) {
                                // Only display calendar data when settings have been loaded
                                if (!settingsLoaded) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                } else if (hasCalendarPermission) {
                                    if (isCalendarLoading) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator()
                                        }
                                    } else {
                                        CalendarAgendaWidget(
                                            events = calendarEvents,
                                            onEventClick = { event ->
                                                // Open the specific calendar event, pinned to the
                                                // tapped occurrence for recurring series.
                                                launcherViewModel.openCalendarEvent(
                                                    event.eventId,
                                                    event.calendarId,
                                                    event.beginMillis,
                                                    event.endMillis
                                                )
                                            },
                                            leftHanded = appSettings.leftHanded,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                } else {
                                    // If no permission, use the mock data provider
                                    val mockEvents = remember { 
                                        CalendarEventProvider.getUpcomingEvents() 
                                    }
                                    
                                    CalendarAgendaWidget(
                                        events = mockEvents,
                                        onEventClick = { event ->
                                            // For mock events, just request calendar permission
                                            calendarViewModel.initialize()
                                        },
                                        leftHanded = appSettings.leftHanded,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                    
                    // Drawer swipe zones (Layer 1) — a guaranteed, always-available way to
                    // open the drawer, independent of whatever is scrolling underneath.
                    //
                    // Both are padded above `mandatorySystemGestures`: on gesture-nav the
                    // bottom band belongs to the system's home gesture, which wins the first
                    // swipe and made the drawer feel like it "only works on the 2nd try".
                    // That band cannot be excluded by an app — the fix is to sit above it.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(
                                WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom)
                            )
                            .height(100.dp)
                            .pointerInput(drawerSwipe) { detectDrawerSwipe(drawerSwipe) }
                    )

                    // Column beside the FAB, mirrored in left-handed mode. `systemGestureExclusion`
                    // keeps the back gesture off it; the platform caps exclusions at 200dp per
                    // edge, so the column is sized to what can actually be claimed.
                    Box(
                        modifier = Modifier
                            .align(if (appSettings.leftHanded) Alignment.BottomStart else Alignment.BottomEnd)
                            .windowInsetsPadding(
                                WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom)
                            )
                            .padding(bottom = 100.dp)
                            .width(80.dp)
                            .height(200.dp)
                            .systemGestureExclusion()
                            .pointerInput(drawerSwipe) { detectDrawerSwipe(drawerSwipe) }
                    )
                }
            }
        }
        }
        }

        // App drawer — an overlay on the home screen rather than a replacement for it, so it
        // can sit partly open under the finger. Composed only while it is actually on screen.
        if (drawerSwipe.isVisible) {
            if (drawerSwipe.isOpen) {
                BackHandler { drawerSwipe.close() }
            }

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val progress = drawerSwipe.progress
                        translationY = DrawerTransition.drawerTranslationY(progress, size.height)
                        alpha = DrawerTransition.drawerAlpha(progress)
                    },
                // Transparent, not `colorScheme.background`. An opaque panel sliding over the
                // translucent home screen is exactly what made the two read as separate
                // screens; the full-screen 60% scrim below already carries readability, the
                // same way it does for the home screen.
                color = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) {
                AppDrawer(
                    modifier = Modifier.fillMaxSize(),
                    apps = apps,
                    onAppClick = { app ->
                        launcherViewModel.launchApp(app.packageName, app.launchIntent, app.shortcutId)
                        drawerSwipe.close()
                    },
                    onNotificationPullDown = {
                        drawerSwipe.close()
                    },
                    onAppSettings = { app ->
                        launcherViewModel.openAppSettings(app.packageName)
                    },
                    onAppUninstall = { app ->
                        launcherViewModel.uninstallApp(app.packageName)
                    },
                    onResetAppCounter = { app ->
                        launcherViewModel.resetAppCounter(app.packageName)
                    },
                    onAppHide = { app ->
                        launcherViewModel.setAppHidden(app, hidden = true)
                    },
                    onAppRename = { app, customName ->
                        launcherViewModel.setAppRename(app, customName)
                    },
                    leftHanded = appSettings.leftHanded,
                    // Hold the keyboard back until the drawer has actually arrived, so a slow
                    // swipe doesn't throw the IME up after a few pixels of travel.
                    keyboardEnabled = drawerSwipe.isFullyOpen
                )
            }
        }

        // Welcome narration — shown on first launch and replayable from Settings.
        // Once the narration is done, a storage location is mandatory: tasks are
        // persisted to a user-chosen JSON file, and without one created tasks
        // cannot be saved or shown. The gate also catches the case where a path
        // is ever lost, instead of silently dropping tasks.
        if (isWelcomeVisible) {
            WelcomeScreen(
                primaryColor = MaterialTheme.colorScheme.primary,
                onComplete = {
                    tutorialViewModel.dismissTutorial()
                    // Offer to become the default launcher right after onboarding.
                    if (!isAppDefaultLauncher(context)) {
                        defaultLauncherRequest.launchSafe(buildDefaultLauncherIntent(context))
                    }
                }
            )
        } else if (settingsLoaded && appSettings.tutorialCompleted && appSettings.taskFilePath.isEmpty()) {
            StorageSetupScreen(
                primaryColor = MaterialTheme.colorScheme.primary,
                onChooseFolder = {
                    folderPickerLauncher.launchSafe(
                        input = null,
                        context = context,
                        errorMessage = "No folder picker available on this device. Defaulting to internal storage.",
                        onActivityNotFound = {
                            // Fallback: create default tasks.json in app's internal files directory so onboarding can complete
                            val defaultFile = java.io.File(context.filesDir, "tasks.json")
                            if (!defaultFile.exists()) {
                                try {
                                    defaultFile.parentFile?.mkdirs()
                                    defaultFile.writeText("""{"version":1,"tasks":[]}""")
                                } catch (e: Exception) {
                                    Log.e("MainActivity", "Error initializing fallback tasks file: ${e.message}", e)
                                }
                            }
                            taskViewModel.updateFilePath(defaultFile.absolutePath)
                        }
                    )
                }
            )
        }
    }
}

/**
 * Multi-functional Floating Action Button with expandable options
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MultiFunctionFAB(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    isPeeking: Boolean,
    onPeekingChange: (Boolean) -> Unit,
    onAddTask: () -> Unit,
    onAddCalendarEvent: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val taskButtonColor = MaterialTheme.colorScheme.secondary  // Uses primaryVariant1 from theme
    val calendarButtonColor = MaterialTheme.colorScheme.secondary  // Uses primaryVariant2 from theme
    
    // Animation specs for smoother animations
    val enterTransition = remember {
        fadeIn(animationSpec = Motion.quick()) +
        expandVertically(
            animationSpec = Motion.standard(),
            expandFrom = Alignment.CenterVertically
        )
    }
    
    val exitTransition = remember {
        fadeOut(animationSpec = Motion.quick()) +
        shrinkVertically(
            animationSpec = Motion.standard(),
            shrinkTowards = Alignment.CenterVertically
        )
    }
    
    // Use Box to align items vertically centered with main FAB
    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        // ----------------
        // Expanded options
        // ----------------
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = spacedBy(16.dp),
            modifier = Modifier.padding(end = 4.dp, bottom = 4.dp)
        ) {
            // Calendar option FAB - only shown when expanded
            AnimatedVisibility(
                visible = expanded,
                enter = enterTransition,
                exit = exitTransition
            ) {
                FloatingActionButton(
                    onClick = onAddCalendarEvent,
                    containerColor = calendarButtonColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "Add Calendar Event",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // Task option FAB - only shown when expanded
            AnimatedVisibility(
                visible = expanded,
                enter = enterTransition,
                exit = exitTransition
            ) {
                FloatingActionButton(
                    onClick = onAddTask,
                    containerColor = taskButtonColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Add Task",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(64.dp)) // Space for main FAB
        }
        
        // ----------------
        // Peek button and main FAB
        // ----------------
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Only show the peek button when FAB is not expanded
            AnimatedVisibility(
                visible = !expanded,
                enter = fadeIn(animationSpec = Motion.quick()),
                exit = fadeOut(animationSpec = Motion.quick())
            ) {
                IconButton(
                    onClick = { }, 
                    modifier = Modifier
                        .pointerInteropFilter { event ->
                            when (event.action) {
                                MotionEvent.ACTION_DOWN -> {
                                    onPeekingChange(true)
                                    true
                                }
                                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                    onPeekingChange(false)
                                    true
                                }
                                else -> false
                            }
                        }
                        .size(48.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Peek Next Time Horizon",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            // Main FAB - toggles expansion
            FloatingActionButton(
                onClick = { onExpandedChange(!expanded) },
                containerColor = primaryColor,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                // Animate the plus icon to rotate when expanded
                val rotation by animateFloatAsState(
                    targetValue = if (expanded) 45f else 0f,
                    animationSpec = Motion.standard(),
                    label = "FabRotation"
                )
                
                Icon(
                    Icons.Default.Add,
                    contentDescription = if (expanded) "Close Menu" else "Open Menu",
                    modifier = Modifier.graphicsLayer { rotationZ = rotation }
                )
            }
        }
    }
}

/**
 * Calculate progress for a given time horizon
 */
@Composable
private fun calculateProgress(timeHorizon: TimeHorizon): Float {
    val now = LocalDateTime.now()
    
    // Calculate progress and ensure it's at least 1% visible
    return when (timeHorizon) {
        TimeHorizon.Today -> {
            val startOfDay = now.with(LocalTime.MIN)
            val endOfDay = now.with(LocalTime.MAX)
            val totalMinutes = ChronoUnit.MINUTES.between(startOfDay, endOfDay)
            val elapsedMinutes = ChronoUnit.MINUTES.between(startOfDay, now)
            (elapsedMinutes.toFloat() / totalMinutes.toFloat()).coerceIn(0.01f, 1f)
        }
        TimeHorizon.ThisWeek -> {
            val startOfWeek = now.with(LocalTime.MIN).minusDays(now.dayOfWeek.value.toLong() - 1)
            val endOfWeek = startOfWeek.plusDays(6).with(LocalTime.MAX)
            val totalMinutes = ChronoUnit.MINUTES.between(startOfWeek, endOfWeek)
            val elapsedMinutes = ChronoUnit.MINUTES.between(startOfWeek, now)
            (elapsedMinutes.toFloat() / totalMinutes.toFloat()).coerceIn(0.01f, 1f)
        }
        TimeHorizon.ThisMonth -> {
            val startOfMonth = now.withDayOfMonth(1).with(LocalTime.MIN)
            val endOfMonth = startOfMonth.plusMonths(1).minusDays(1).with(LocalTime.MAX)
            val totalMinutes = ChronoUnit.MINUTES.between(startOfMonth, endOfMonth)
            val elapsedMinutes = ChronoUnit.MINUTES.between(startOfMonth, now)
            (elapsedMinutes.toFloat() / totalMinutes.toFloat()).coerceIn(0.01f, 1f)
        }
        TimeHorizon.ThisYear -> {
            val startOfYear = now.withMonth(1).withDayOfMonth(1).with(LocalTime.MIN)
            val endOfYear = startOfYear.plusYears(1).minusDays(1).with(LocalTime.MAX)
            val totalMinutes = ChronoUnit.MINUTES.between(startOfYear, endOfYear)
            val elapsedMinutes = ChronoUnit.MINUTES.between(startOfYear, now)
            (elapsedMinutes.toFloat() / totalMinutes.toFloat()).coerceIn(0.01f, 1f)
        }
        TimeHorizon.ThisLife -> {
            // For life, we'll use a fixed age of 100 years as the total duration
            val birthDate = now.minusYears(30) // Assuming 30 years old as a default
            val deathDate = birthDate.plusYears(100)
            val totalMinutes = ChronoUnit.MINUTES.between(birthDate, deathDate)
            val elapsedMinutes = ChronoUnit.MINUTES.between(birthDate, now)
            (elapsedMinutes.toFloat() / totalMinutes.toFloat()).coerceIn(0.01f, 1f)
        }
    }
}
