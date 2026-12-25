package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.InterventionMethod
import com.example.notifications.ReminderScheduler
import com.example.ui.DreamBreakerViewModel
import com.example.ui.components.QuickLogBottomSheet
import com.example.ui.components.WelcomePhilosophyDialog
import com.example.ui.screens.ExerciseSessionScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.TrackScreen
import com.example.ui.theme.DreamBreakerTheme

enum class DreamDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", R.string.nav_today, Icons.Rounded.Home, Icons.Outlined.Home),
    FOCUS("focus", R.string.nav_focus, Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement),
    SLEEP("sleep", R.string.nav_sleep, Icons.Rounded.Bedtime, Icons.Outlined.Bedtime),
    TRACK("track", R.string.nav_track, Icons.Rounded.Insights, Icons.Outlined.Insights),
    SETTINGS("settings", R.string.nav_settings, Icons.Rounded.Tune, Icons.Outlined.Tune)
}

class MainActivity : ComponentActivity() {

    private val viewModel: DreamBreakerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.ensureNotificationChannel(this)
        handleNotificationIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val showQuickLog by viewModel.showQuickLogSheet.collectAsStateWithLifecycle()
            val activeExercise by viewModel.activeExercise.collectAsStateWithLifecycle()

            DreamBreakerTheme(themeMode = uiState.prefs.themeMode) {
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) {
                    viewModel.refreshNotificationPermission()
                }

                val requestNotifPermission: () -> Unit = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.refreshNotificationPermission()
                    }
                }

                if (activeExercise != null) {
                    val current = activeExercise!!
                    ExerciseSessionScreen(
                        exercise = current,
                        initialVoiceEnabled = uiState.prefs.voiceGuidanceEnabled,
                        voiceEngine = viewModel.voiceEngine,
                        onComplete = { duration, rating ->
                            viewModel.completeExercise(current, duration, rating)
                        },
                        onClose = { viewModel.closeExercise() }
                    )
                } else {
                    DreamBreakerShell(
                        viewModel = viewModel,
                        onRequestNotificationPermission = requestNotifPermission
                    )
                }

                if (showQuickLog) {
                    QuickLogBottomSheet(
                        onDismiss = { viewModel.closeQuickLogSheet() },
                        onSave = { ctx, note -> viewModel.logDaydream(ctx, note) }
                    )
                }

                if (!uiState.prefs.welcomeDismissed) {
                    WelcomePhilosophyDialog(
                        onAccept = {
                            viewModel.dismissWelcome()
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !ReminderScheduler.hasNotificationPermission(this@MainActivity)
                            ) {
                                requestNotifPermission()
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshNotificationPermission()
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val action = intent?.getStringExtra(ReminderScheduler.EXTRA_ACTION_ROUTE) ?: return
        when (action) {
            ReminderScheduler.ROUTE_ACTION_FOCUS -> {
                val methodKey = intent.getStringExtra(ReminderScheduler.EXTRA_METHOD_KEY)
                val method = methodKey?.let { InterventionMethod.fromKey(it) }
                viewModel.startPreferredIntervention(method)
            }
            ReminderScheduler.ROUTE_ACTION_LOG -> {
                viewModel.openQuickLogSheet()
            }
        }
        intent.removeExtra(ReminderScheduler.EXTRA_ACTION_ROUTE)
    }
}

@Composable
private fun DreamBreakerShell(
    viewModel: DreamBreakerViewModel,
    onRequestNotificationPermission: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val navigateTo: (DreamDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp
                    ) {
                        DreamDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        DreamDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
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
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = DreamDestination.TODAY.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(DreamDestination.TODAY.route) {
                            TodayScreen(
                                uiState = uiState,
                                onStartFocus = { viewModel.startPreferredIntervention() },
                                onOpenQuickLog = { viewModel.openQuickLogSheet() },
                                onOpenExercise = { viewModel.startExercise(it) },
                                onToggleReminders = { viewModel.setRemindersEnabled(it) },
                                onNavigateToSleep = { navigateTo(DreamDestination.SLEEP) },
                                onNavigateToSettings = { navigateTo(DreamDestination.SETTINGS) },
                                onNavigateToFocus = { navigateTo(DreamDestination.FOCUS) }
                            )
                        }
                        composable(DreamDestination.FOCUS.route) {
                            FocusScreen(
                                uiState = uiState,
                                onOpenExercise = { viewModel.startExercise(it) },
                                onStartPreferredIntervention = { viewModel.startPreferredIntervention() },
                                onToggleVoiceGuidance = { viewModel.setVoiceGuidanceEnabled(it) }
                            )
                        }
                        composable(DreamDestination.SLEEP.route) {
                            SleepScreen(
                                uiState = uiState,
                                onToggleSleepSilence = { viewModel.setSleepSilenceActive(it) },
                                onToggleSound = { viewModel.toggleAmbientSound(it) },
                                onVolumeChange = { viewModel.setAmbientVolume(it) },
                                onTimerSelect = { viewModel.setSleepTimerMinutes(it) },
                                onStopSound = { viewModel.stopAmbientSound() },
                                onOpenRoutine = { viewModel.startExercise(it) }
                            )
                        }
                        composable(DreamDestination.TRACK.route) {
                            TrackScreen(
                                uiState = uiState,
                                onSetChartDays = { viewModel.setChartDays(it) },
                                onOpenQuickLog = { viewModel.openQuickLogSheet() },
                                onDeleteLog = { viewModel.deleteLog(it) }
                            )
                        }
                        composable(DreamDestination.SETTINGS.route) {
                            SettingsScreen(
                                uiState = uiState,
                                onRequestNotificationPermission = onRequestNotificationPermission,
                                onTestReminder = { viewModel.sendTestReminder() },
                                onToggleReminders = { viewModel.setRemindersEnabled(it) },
                                onSetGlobalInterval = { viewModel.setGlobalIntervalMinutes(it) },
                                onSetVibrationPattern = { viewModel.setVibrationPattern(it) },
                                onSetSoundEnabled = { viewModel.setSoundEnabled(it) },
                                onSetVoiceGuidance = { viewModel.setVoiceGuidanceEnabled(it) },
                                onSetInterventionDuration = { viewModel.setInterventionDurationSeconds(it) },
                                onSetPreferredMethod = { viewModel.setPreferredMethod(it) },
                                onSetSleepWindow = { s, e -> viewModel.setSleepWindow(s, e) },
                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                onSetDailyGoal = { viewModel.setDailyFocusGoal(it) },
                                onSaveSchedule = { viewModel.saveSchedule(it) },
                                onToggleSchedule = { s, en -> viewModel.toggleSchedule(s, en) },
                                onDeleteSchedule = { viewModel.deleteSchedule(it) },
                                onClearAllLogs = { viewModel.clearAllLogs() }
                            )
                        }
                    }
                }
            }
        }
    }
}
