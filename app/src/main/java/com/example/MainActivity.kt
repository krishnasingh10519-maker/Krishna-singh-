package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsGymnastics
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.OXYGEN_PALETTES
import com.example.data.formatTimeShort
import com.example.data.todayStr
import com.example.ui.components.OxygenAmbientBackground
import com.example.ui.components.OxygenConfettiOverlay
import com.example.ui.components.OxygenDropdownField
import com.example.ui.components.OxygenPrimaryButton
import com.example.ui.components.OxygenSplashOverlay
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CalisthenicsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FitnessScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LovedOnesScreen
import com.example.ui.screens.PhoneUsageScreen
import com.example.ui.screens.SavesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.LocalOxygenStyle
import com.example.ui.theme.OxygenOSTheme
import com.example.viewmodel.OxygenRoute
import com.example.viewmodel.OxygenViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: OxygenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()

            OxygenOSTheme(
                themeMode = uiState.state.theme,
                paletteName = uiState.state.pal,
                cardStyle = uiState.state.card,
                animStyle = uiState.state.anim,
            ) {
                OxygenOsApp(
                    viewModel = viewModel,
                    uiState = uiState,
                    restTimer = restTimer,
                )
            }
        }
    }
}

private fun routeIcon(route: OxygenRoute, filled: Boolean = false): ImageVector = when (route) {
    OxygenRoute.DASHBOARD -> if (filled) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
    OxygenRoute.TASKS -> if (filled) Icons.Filled.CheckBox else Icons.Outlined.CheckBox
    OxygenRoute.HABITS -> if (filled) Icons.Filled.TrendingUp else Icons.Outlined.TrendingUp
    OxygenRoute.CALENDAR -> Icons.Outlined.CalendarMonth
    OxygenRoute.JOURNAL -> Icons.Outlined.Book
    OxygenRoute.FITNESS -> if (filled) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
    OxygenRoute.CALISTHENICS -> Icons.Outlined.SportsGymnastics
    OxygenRoute.PHONE -> Icons.Outlined.PhoneAndroid
    OxygenRoute.LOVED -> Icons.Outlined.FavoriteBorder
    OxygenRoute.ANALYTICS -> Icons.Outlined.BarChart
    OxygenRoute.ASSISTANT -> Icons.Outlined.AutoAwesome
    OxygenRoute.SAVES -> Icons.Outlined.Storage
    OxygenRoute.SETTINGS -> Icons.Outlined.Settings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OxygenOsApp(
    viewModel: OxygenViewModel,
    uiState: com.example.viewmodel.OxygenUiState,
    restTimer: com.example.viewmodel.RestTimerState,
) {
    val context = LocalContext.current
    val style = LocalOxygenStyle.current
    var showMoreSheet by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    // SAF JSON Backup Export / Import
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val json = viewModel.exportBackupJson()
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
            toastMessage = "Backup saved ✓"
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader().readText()
                }
            }.getOrNull()?.let { text ->
                viewModel.restoreFromBackupJson(text)
            }
        }
    }

    // Collect toast & confetti events
    LaunchedEffect(Unit) {
        viewModel.effects.collect { fx ->
            toastMessage = fx.message
            if (fx.confetti) confettiTrigger++
        }
    }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2000)
            toastMessage = null
        }
    }

    // Return to Dashboard on system Back from any secondary screen
    BackHandler(enabled = uiState.route != OxygenRoute.DASHBOARD) {
        viewModel.navigate(OxygenRoute.DASHBOARD)
    }

    val primaryBottomRoutes = listOf(
        OxygenRoute.DASHBOARD,
        OxygenRoute.TASKS,
        OxygenRoute.HABITS,
        OxygenRoute.FITNESS,
    )

    OxygenAmbientBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!isExpanded) {
                        OxygenBottomBar(
                            currentRoute = uiState.route,
                            primaryRoutes = primaryBottomRoutes,
                            onSelectRoute = { viewModel.navigate(it) },
                            onOpenMore = { showMoreSheet = true },
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isExpanded) {
                        // Tablet/foldable persistent NavigationRail with all 13 screens
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            header = {
                                OxygenWordmark(modifier = Modifier.padding(vertical = 12.dp))
                            },
                        ) {
                            OxygenRoute.entries.forEach { route ->
                                val selected = uiState.route == route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigate(route) },
                                    icon = { Icon(routeIcon(route, selected), contentDescription = route.label) },
                                    label = { Text(route.shortLabel, maxLines = 1) },
                                )
                            }
                        }
                    }

                    // Main scrolling workspace
                    val scrollState = rememberScrollState()
                    LaunchedEffect(uiState.route) {
                        scrollState.scrollTo(0)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 820.dp)
                                .fillMaxWidth()
                                .verticalScroll(scrollState)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            // Top status & action bar matching Oxygen OS v5
                            TopUtilityBar(
                                isExpanded = isExpanded,
                                savedAt = uiState.state.savedAt,
                                activePalette = uiState.state.pal ?: "Maroon",
                                onSelectPalette = viewModel::setPalette,
                                onToggleTheme = viewModel::toggleTheme,
                                onSaveProgress = { viewModel.saveProgressSnapshot() },
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // Animated screen switch
                            AnimatedContent(
                                targetState = uiState.route,
                                transitionSpec = {
                                    when (style.animStyle) {
                                        "off" -> fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                        "slide" -> (fadeIn(tween(240)) + slideInHorizontally { it / 6 }) togetherWith fadeOut(tween(150))
                                        "zoom" -> (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(150))
                                        "minimal" -> fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                        else -> (fadeIn(tween(260)) + slideInVertically { 28 }) togetherWith fadeOut(tween(140))
                                    }
                                },
                                label = "oxygen_screen",
                            ) { route ->
                                when (route) {
                                    OxygenRoute.DASHBOARD -> DashboardScreen(
                                        state = uiState.state,
                                        onQuickAddTask = { viewModel.addTask(it) },
                                        onNavigate = viewModel::navigate,
                                    )
                                    OxygenRoute.TASKS -> TasksScreen(
                                        state = uiState.state,
                                        onAddTask = viewModel::addTask,
                                        onToggleTask = viewModel::toggleTask,
                                        onDeleteTask = viewModel::deleteTask,
                                    )
                                    OxygenRoute.HABITS -> HabitsScreen(
                                        state = uiState.state,
                                        onAddHabit = viewModel::addHabit,
                                        onToggleHabitToday = viewModel::toggleHabitToday,
                                        onDeleteHabit = viewModel::deleteHabit,
                                    )
                                    OxygenRoute.CALENDAR -> CalendarScreen(
                                        state = uiState.state,
                                        year = uiState.calendarYear,
                                        month = uiState.calendarMonth,
                                        selectedDay = uiState.selectedDay,
                                        onShiftMonth = viewModel::shiftCalendarMonth,
                                        onSelectDay = viewModel::selectDay,
                                        onAddEvent = viewModel::addEvent,
                                        onDeleteEvent = viewModel::deleteEvent,
                                    )
                                    OxygenRoute.JOURNAL -> JournalScreen(
                                        state = uiState.state,
                                        journalDate = uiState.journalDate,
                                        onOpenDate = viewModel::openJournalDate,
                                        onSetMood = viewModel::setMood,
                                        onSaveJournal = { viewModel.saveJournal(it) },
                                    )
                                    OxygenRoute.FITNESS -> FitnessScreen(
                                        state = uiState.state,
                                        selectedArea = uiState.selectedArea,
                                        bodyView = uiState.bodyView,
                                        flexMuscle = uiState.flexMuscle,
                                        restTimer = restTimer,
                                        onSelectArea = viewModel::selectArea,
                                        onSetBodyView = viewModel::setBodyView,
                                        onSetWorkoutGoal = viewModel::setWorkoutGoal,
                                        onAddWorkout = viewModel::addWorkout,
                                        onDeleteWorkout = viewModel::deleteWorkout,
                                        onStartTimer = viewModel::startRestTimer,
                                        onStopTimer = viewModel::stopRestTimer,
                                    )
                                    OxygenRoute.CALISTHENICS -> CalisthenicsScreen(
                                        state = uiState.state,
                                        onToggleSkillStep = viewModel::toggleCalisthenicsStep,
                                        onSelectWeek = viewModel::selectPlanWeek,
                                        onAddWeek = viewModel::addPlanWeek,
                                        onRenameWeek = viewModel::renamePlanWeek,
                                        onDeleteWeek = viewModel::deleteCurrentPlanWeek,
                                        onSetPlanDayText = viewModel::setPlanDayText,
                                        onTogglePlanDayDone = viewModel::togglePlanDayDone,
                                        onAddRoutine = viewModel::addRoutine,
                                        onUpdateRoutine = viewModel::updateRoutine,
                                        onAddRoutineItem = viewModel::addRoutineItem,
                                        onDeleteRoutineItem = viewModel::deleteRoutineItem,
                                        onDeleteRoutine = viewModel::deleteRoutine,
                                        onLogRoutine = viewModel::logRoutine,
                                    )
                                    OxygenRoute.PHONE -> PhoneUsageScreen(
                                        state = uiState.state,
                                        onSavePhone = viewModel::savePhoneUsage,
                                    )
                                    OxygenRoute.LOVED -> LovedOnesScreen(
                                        state = uiState.state,
                                        onAddLovedOne = viewModel::addLovedOne,
                                        onLogTime = viewModel::logLovedOneTime,
                                        onDeleteLovedOne = viewModel::deleteLovedOne,
                                    )
                                    OxygenRoute.ANALYTICS -> AnalyticsScreen(
                                        state = uiState.state,
                                        backupMessage = uiState.backupMessage,
                                        onSetRange = viewModel::setRange,
                                        onExportFile = { exportLauncher.launch("oxygen-os-backup-${todayStr()}.json") },
                                        onImportFile = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                        onRestoreText = viewModel::restoreFromBackupJson,
                                    )
                                    OxygenRoute.ASSISTANT -> AssistantScreen(state = uiState.state)
                                    OxygenRoute.SAVES -> SavesScreen(
                                        snapshots = uiState.snapshots,
                                        confirmKey = uiState.confirmKey,
                                        summaryFor = viewModel::snapshotSummary,
                                        onSaveSnapshot = viewModel::saveProgressSnapshot,
                                        onRestoreSnapshot = viewModel::restoreSnapshot,
                                        onDeleteSnapshot = viewModel::deleteSnapshot,
                                    )
                                    OxygenRoute.SETTINGS -> SettingsScreen(
                                        state = uiState.state,
                                        snapshotCount = uiState.snapshots.size,
                                        confirmKey = uiState.confirmKey,
                                        onSetName = viewModel::setName,
                                        onSetThemeMode = viewModel::setThemeMode,
                                        onSetPalette = viewModel::setPalette,
                                        onSetAnimStyle = viewModel::setAnimStyle,
                                        onSetCardStyle = viewModel::setCardStyle,
                                        onSetCelebrations = viewModel::setCelebrations,
                                        onReplayAnimations = viewModel::replayAnimations,
                                        onSetWorkoutGoal = viewModel::setWorkoutGoal,
                                        onSetPhoneGoal = viewModel::setPhoneGoal,
                                        onSetDefaultCategory = viewModel::setDefaultCategory,
                                        onSetDefaultPriority = viewModel::setDefaultPriority,
                                        onExportFile = { exportLauncher.launch("oxygen-os-backup-${todayStr()}.json") },
                                        onClearCompleted = viewModel::clearCompletedTasks,
                                        onEraseAll = viewModel::resetAllData,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }

            // "More" drawer sheet with all 13 Oxygen OS modules
            if (showMoreSheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showMoreSheet = false },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                    ) {
                        OxygenWordmark()
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "All modules",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OxygenRoute.entries.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowItems.forEach { route ->
                                    val isActive = uiState.route == route
                                    val shape = RoundedCornerShape(14.dp)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(shape)
                                            .background(
                                                if (isActive) style.accent.copy(alpha = 0.22f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            )
                                            .border(
                                                width = if (isActive) 1.5.dp else 1.dp,
                                                color = if (isActive) style.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                shape = shape,
                                            )
                                            .clickable {
                                                viewModel.navigate(route)
                                                showMoreSheet = false
                                            }
                                            .padding(vertical = 12.dp, horizontal = 6.dp)
                                            .testTag("more_item_${route.name.lowercase()}"),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = routeIcon(route, isActive),
                                            contentDescription = route.label,
                                            tint = if (isActive) style.accent else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Text(
                                            text = route.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }

            // Toast notification pill
            if (toastMessage != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 90.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(MaterialTheme.colorScheme.onSurface)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = toastMessage.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.background,
                    )
                }
            }

            // Confetti celebration overlay
            OxygenConfettiOverlay(trigger = confettiTrigger)

            // Subtle Oxygen OS splash intro
            OxygenSplashOverlay(visible = uiState.showSplash)
        }
    }
}

@Composable
private fun OxygenWordmark(modifier: Modifier = Modifier) {
    val style = LocalOxygenStyle.current
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("OXYGEN ") }
                withStyle(SpanStyle(color = style.accent)) { append("OS") }
            },
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
            ),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "v5",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 2.dp),
        )
    }
}

@Composable
private fun TopUtilityBar(
    isExpanded: Boolean,
    savedAt: Long,
    activePalette: String,
    onSelectPalette: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onSaveProgress: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                if (!isExpanded) {
                    OxygenWordmark()
                }
                Text(
                    text = "✓ Autosaved ${formatTimeShort(savedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                OxygenDropdownField(
                    label = "",
                    options = OXYGEN_PALETTES.map { it.name },
                    selected = activePalette,
                    onSelect = onSelectPalette,
                )
                IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("theme_toggle_button")) {
                    Icon(
                        imageVector = Icons.Outlined.Contrast,
                        contentDescription = "Toggle light or dark mode",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
                OxygenPrimaryButton(
                    text = "Save",
                    onClick = onSaveProgress,
                    modifier = Modifier.testTag("top_save_progress_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun OxygenBottomBar(
    currentRoute: OxygenRoute,
    primaryRoutes: List<OxygenRoute>,
    onSelectRoute: (OxygenRoute) -> Unit,
    onOpenMore: () -> Unit,
) {
    val style = LocalOxygenStyle.current
    val isMoreActive = currentRoute !in primaryRoutes

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        windowInsets = WindowInsets.navigationBars,
    ) {
        primaryRoutes.forEach { route ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectRoute(route) },
                icon = {
                    Icon(
                        imageVector = routeIcon(route, selected),
                        contentDescription = route.label,
                    )
                },
                label = { Text(route.shortLabel, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = style.accent,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = style.accent.copy(alpha = 0.18f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
        NavigationBarItem(
            selected = isMoreActive,
            onClick = onOpenMore,
            icon = {
                Icon(
                    imageVector = if (isMoreActive) Icons.Filled.GridView else Icons.Outlined.GridView,
                    contentDescription = "All modules",
                )
            },
            label = { Text("More", maxLines = 1) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = style.accent,
                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                indicatorColor = style.accent.copy(alpha = 0.18f),
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
    }
}
