package app.zabanino.kids.ui.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.zabanino.kids.core.adaptive.LocalAdaptiveInfo
import app.zabanino.kids.core.adaptive.calculateAdaptiveLayoutInfo
import app.zabanino.kids.core.localization.LocalAppLanguage
import app.zabanino.kids.core.localization.tr
import app.zabanino.kids.core.theme.PetalColors
import app.zabanino.kids.core.theme.ZabaninoTheme
import app.zabanino.kids.data.model.EducationalGameType
import app.zabanino.kids.data.model.LearningBookLevel
import app.zabanino.kids.data.model.learningPackDisplayName
import app.zabanino.kids.ui.state.LearningSeriesCatalogUiState
import app.zabanino.kids.data.settings.UiLanguage
import app.zabanino.kids.domain.exercisegenerator.CustomExerciseGenerator
import app.zabanino.kids.ui.components.PetalCard
import app.zabanino.kids.ui.components.PipEmotion
import app.zabanino.kids.ui.components.PipMascot
import app.zabanino.kids.ui.components.PrimaryPillButton
import app.zabanino.kids.ui.components.SecondaryPillButton
import app.zabanino.kids.ui.components.TagPill
import app.zabanino.kids.ui.features.assessments.CambridgeStartersScreen
import app.zabanino.kids.ui.features.assessments.CheckpointScreen
import app.zabanino.kids.ui.features.audio.ListeningSpeakingScreen
import app.zabanino.kids.ui.features.curriculum.CurriculumMapScreen
import app.zabanino.kids.ui.features.curriculum.UnitOverviewScreen
import app.zabanino.kids.ui.features.cutouts.CutoutsPrintablesScreen
import app.zabanino.kids.ui.features.exercise.ExerciseRunnerScreen
import app.zabanino.kids.ui.features.games.GameHubScreen
import app.zabanino.kids.ui.features.games.GamePlayScreen
import app.zabanino.kids.ui.features.home.HomeDashboardScreen
import app.zabanino.kids.ui.features.library.LearningSeriesLibraryScreen
import app.zabanino.kids.ui.features.lesson.LessonScreen
import app.zabanino.kids.ui.features.lesson.VocabularyExplorerScreen
import app.zabanino.kids.ui.features.onboarding.OnboardingScreen
import app.zabanino.kids.ui.features.onboarding.SplashScreen
import app.zabanino.kids.ui.features.progress.ProgressAndAchievementsScreen
import app.zabanino.kids.ui.features.progress.ReviewCenterScreen
import app.zabanino.kids.ui.features.settings.AboutScreen
import app.zabanino.kids.ui.features.settings.AppUpdateScreen
import app.zabanino.kids.ui.features.settings.ParentAreaScreen
import app.zabanino.kids.ui.features.settings.PrivateFeedbackScreen
import app.zabanino.kids.ui.features.settings.ProfilesScreen
import app.zabanino.kids.ui.features.settings.SettingsScreen
import app.zabanino.kids.ui.state.AppUiState
import app.zabanino.kids.ui.state.AppViewModel

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val CURRICULUM = "curriculum"
    const val SERIES_LIBRARY = "series_library"
    const val GAMES = "games"
    const val REVIEW = "review"
    const val PROGRESS = "progress"
    const val UNIT_OVERVIEW = "unit/{unitId}"
    const val LESSON = "lesson/{unitId}/{lessonId}"
    const val VOCAB = "vocab/{unitId}"
    const val EXERCISES = "exercises/{unitId}/{extra}"
    const val GAME_PLAY = "game/{gameType}/{unitId}"
    const val LISTENING_STUDIO = "listening/{unitId}"
    const val CHECKPOINT = "checkpoint/{checkpointId}"
    const val STARTERS = "starters"
    const val CUTOUTS = "cutouts"
    const val SETTINGS = "settings"
    const val PROFILES = "profiles"
    const val PARENT_AREA = "parent_area"
    const val FEEDBACK_REPORT = "feedback_report"
    const val APP_UPDATE = "app_update"
    const val ABOUT = "about"

    fun unit(unitId: String) = "unit/$unitId"
    fun lesson(unitId: String, lessonId: String) = "lesson/$unitId/$lessonId"
    fun vocab(unitId: String) = "vocab/$unitId"
    fun exercises(unitId: String, extra: Boolean = false) = "exercises/$unitId/$extra"
    fun gamePlay(type: EducationalGameType, unitId: String) = "game/${type.name}/$unitId"
    fun listening(unitId: String = "welcome") = "listening/$unitId"
    fun checkpoint(checkpointId: String) = "checkpoint/$checkpointId"
}

private data class TopNavItem(
    val route: String,
    val labelFa: String,
    val labelEn: String,
    val icon: ImageVector,
)

private val topNavItems = listOf(
    TopNavItem(Routes.HOME, "خانه", "Home", Icons.Rounded.Home),
    TopNavItem(Routes.CURRICULUM, "کتاب", "Units", Icons.AutoMirrored.Rounded.MenuBook),
    TopNavItem(Routes.GAMES, "بازی‌ها", "Games", Icons.Rounded.SportsEsports),
    TopNavItem(Routes.REVIEW, "مرور", "Review", Icons.Rounded.AutoAwesome),
    TopNavItem(Routes.PROGRESS, "پیشرفت", "Progress", Icons.Rounded.EmojiEvents),
)

@Composable
fun ZabaninoAppRoot(
    viewModel: AppViewModel,
    initialRoute: String = Routes.SPLASH,
    deepLinkUnitId: String? = null,
    autoNavigateSplash: Boolean = true,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val seriesCatalogState by viewModel.seriesCatalogState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    LaunchedEffect(deepLinkUnitId, state.isLoading) {
        if (!state.isLoading && !deepLinkUnitId.isNullOrBlank()) {
            if (deepLinkUnitId.startsWith("checkpoint_")) {
                navController.navigate(Routes.checkpoint(deepLinkUnitId))
            } else if (!state.isUnitLocked(deepLinkUnitId)) {
                navController.navigate(Routes.unit(deepLinkUnitId))
            }
        }
    }

    ZabaninoAppShell(
        state = state,
        viewModel = viewModel,
        navController = navController,
        initialRoute = initialRoute,
        autoNavigateSplash = autoNavigateSplash,
        seriesCatalogState = seriesCatalogState,
    )
}

private val parentSafeRoutes = setOf(
    Routes.SPLASH,
    Routes.ONBOARDING,
    Routes.SETTINGS,
    Routes.PROFILES,
    Routes.PARENT_AREA,
    Routes.FEEDBACK_REPORT,
    Routes.APP_UPDATE,
    Routes.ABOUT,
)

@Composable
fun ZabaninoAppShell(
    state: AppUiState,
    viewModel: AppViewModel,
    navController: NavHostController,
    initialRoute: String = Routes.SPLASH,
    autoNavigateSplash: Boolean = true,
    seriesCatalogState: LearningSeriesCatalogUiState = LearningSeriesCatalogUiState(),
    currentHourOverride: Int? = null,
    nowMsOverride: Long? = null,
) {
    val isPersian = state.settings.language == UiLanguage.PERSIAN
    val layoutDir = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val activityContext = LocalContext.current
    var lastRootBackAtMs by remember { mutableLongStateOf(0L) }
    var rootBackArmed by remember { mutableStateOf(false) }
    var clockNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(currentHourOverride, nowMsOverride) {
        while (currentHourOverride == null || nowMsOverride == null) {
            delay(60_000L)
            clockNowMs = System.currentTimeMillis()
        }
    }

    LaunchedEffect(state.newlyUnlockedBadge) {
        val badge = state.newlyUnlockedBadge
        if (badge != null) {
            val text = if (isPersian) "مدال جدید باز شد: ${badge.titleFa}" else "New Badge Unlocked: ${badge.titleEn}"
            snackbarHostState.showSnackbar(text)
            viewModel.dismissBadgeBanner()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val adaptive = calculateAdaptiveLayoutInfo(maxWidth, maxHeight)

        CompositionLocalProvider(
            LocalAppLanguage provides state.settings.language,
            LocalLayoutDirection provides layoutDir,
            LocalAdaptiveInfo provides adaptive,
        ) {
            ZabaninoTheme(
                themeMode = state.settings.themeMode,
                isPersian = isPersian,
                textScaleMultiplier = state.settings.textScaleMultiplier,
                reduceMotion = state.settings.reduceMotion,
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDest = navBackStackEntry?.destination
                val currentRoute = currentDest?.route ?: initialRoute
                val currentHour = currentHourOverride ?: java.util.Calendar.getInstance().apply {
                    timeInMillis = clockNowMs
                }.get(java.util.Calendar.HOUR_OF_DAY)
                val inQuietHours = state.isInQuietHours(currentHour)
                val timeLimitReached = state.isDailyTimeLimitReached(nowMsOverride ?: clockNowMs)
                val showParentalRestGuard = (inQuietHours || timeLimitReached) && currentRoute !in parentSafeRoutes
                val showTopChrome = !showParentalRestGuard && currentRoute in topNavItems.map { it.route }

                LaunchedEffect(currentRoute) { viewModel.stopAudio() }
                val exitBackPrompt = tr("برای خروج، دوباره دکمه برگشت را بزنید", "Press back again to exit")

                fun navigateTopTab(route: String) {
                    if (currentRoute == route) return
                    viewModel.stopAudio()
                    navController.navigate(route) {
                        popUpTo(Routes.HOME) { saveState = false }
                        launchSingleTop = true
                        restoreState = false
                    }
                }

                BackHandler(enabled = currentRoute in setOf(Routes.HOME, Routes.SPLASH, Routes.ONBOARDING)) {
                    val now = SystemClock.elapsedRealtime()
                    if (rootBackArmed && now - lastRootBackAtMs <= 2_000L) {
                        viewModel.stopAudio()
                        activityContext.findHostActivity()?.finish()
                    } else {
                        lastRootBackAtMs = now
                        rootBackArmed = true
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(message = exitBackPrompt)
                        }
                    }
                }

                BackHandler(enabled = currentRoute !in setOf(Routes.HOME, Routes.SPLASH, Routes.ONBOARDING)) {
                    viewModel.stopAudio()
                    // Preserve natural page-by-page back behavior. Top-level tab navigation already
                    // clears stale tab history, so reaching Home cannot walk back through old tabs.
                    val popped = navController.popBackStack()
                    if (!popped) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showTopChrome && !adaptive.useNavigationRail) {
                            NavigationBar {
                                topNavItems.forEach { item ->
                                    val selected = currentDest?.hierarchy?.any { it.route == item.route } == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopTab(item.route) },
                                        icon = { Icon(item.icon, contentDescription = null) },
                                        label = { Text(tr(item.labelFa, item.labelEn)) },
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding),
                    ) {
                        if (showTopChrome && adaptive.useNavigationRail) {
                            NavigationRail {
                                topNavItems.forEach { item ->
                                    val selected = currentDest?.hierarchy?.any { it.route == item.route } == true
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopTab(item.route) },
                                        icon = { Icon(item.icon, contentDescription = null) },
                                        label = { Text(tr(item.labelFa, item.labelEn)) },
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            ZabaninoNavHost(
                                navController = navController,
                                state = state,
                                viewModel = viewModel,
                                startDestination = initialRoute,
                                autoNavigateSplash = autoNavigateSplash,
                                seriesCatalogState = seriesCatalogState,
                            )

                            if (showParentalRestGuard) {
                                ParentalRestGuardOverlay(
                                    isQuietHours = inQuietHours,
                                    quietStartHour = state.settings.quietHoursStartHour,
                                    quietEndHour = state.settings.quietHoursEndHour,
                                    dailyLimitMinutes = state.settings.dailyTimeLimitMinutes,
                                    onOpenParentPanel = { navController.navigate(Routes.PARENT_AREA) },
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentalRestGuardOverlay(
    isQuietHours: Boolean,
    quietStartHour: Int,
    quietEndHour: Int,
    dailyLimitMinutes: Int,
    onOpenParentPanel: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.98f))
            .pointerInput(Unit) { detectTapGestures(onTap = {}) }
            .testTag("parental_rest_guard")
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        PetalCard(
            modifier = Modifier.widthIn(max = 460.dp),
            containerColor = if (isQuietHours) PetalColors.PurpleLight.copy(alpha = 0.55f) else PetalColors.TealLight.copy(alpha = 0.55f),
            borderColor = if (isQuietHours) PetalColors.Purple.copy(alpha = 0.45f) else PetalColors.Teal.copy(alpha = 0.45f),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PipMascot(emotion = PipEmotion.HAPPY, size = 96.dp)
                TagPill(
                    text = if (isQuietHours) {
                        tr("ساعات آرامش و خواب", "Bedtime Quiet Hours")
                    } else {
                        tr("زمان استراحت چشم‌ها", "Screen-Time Rest Break")
                    },
                    color = if (isQuietHours) PetalColors.Purple else PetalColors.Teal,
                )
                Text(
                    text = if (isQuietHours) {
                        tr("شب بخیر قهرمان! الان وقت استراحت است", "Good Night, Explorer! Time to Rest")
                    } else {
                        tr("آفرین! تمرین امروزت عالی بود — وقت استراحت چشم‌هاست", "Great Job Today! Time to Rest Your Eyes")
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (isQuietHours) {
                        tr(
                            "والدین ساعات آرامش شبانه را از ساعت $quietStartHour:00 تا $quietEndHour:00 تنظیم کرده‌اند. فردا با انرژی دوباره برمی‌گردیم!",
                            "Parents enabled Bedtime Quiet Hours ($quietStartHour:00 – $quietEndHour:00). See you tomorrow refreshed and ready to learn!",
                        )
                    } else {
                        tr(
                            "به سقف استفاده روزانه ($dailyLimitMinutes دقیقه) رسیدی! کمی به چشم‌ها استراحت بده و بازی‌های غیردیجیتال انجام بده.",
                            "You reached today's $dailyLimitMinutes-minute healthy screen-time goal! Rest your eyes and try a printable craft or offline game.",
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                PrimaryPillButton(
                    text = tr("ورود به پنل والدین", "Open Parent Panel"),
                    icon = if (isQuietHours) Icons.Rounded.Bedtime else Icons.Rounded.AdminPanelSettings,
                    containerColor = if (isQuietHours) PetalColors.Purple else PetalColors.Teal,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenParentPanel,
                )
                SecondaryPillButton(
                    text = tr("تنظیمات", "Settings"),
                    icon = Icons.Rounded.Settings,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenSettings,
                )
            }
        }
    }
}

@Composable
private fun ZabaninoNavHost(
    navController: NavHostController,
    state: AppUiState,
    viewModel: AppViewModel,
    startDestination: String,
    autoNavigateSplash: Boolean,
    seriesCatalogState: LearningSeriesCatalogUiState,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                isLoading = state.isLoading,
                onboardingCompleted = state.settings.onboardingCompleted,
                autoNavigate = autoNavigateSplash,
                onContinueToOnboarding = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onContinueToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                initialLanguage = state.settings.language,
                onSelectLanguage = viewModel::setLanguage,
                onComplete = { name, avatarId, lang ->
                    viewModel.completeOnboarding(name, avatarId, lang)
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            fun openTopTab(route: String) {
                navController.navigate(route) {
                    popUpTo(Routes.HOME) { saveState = false }
                    launchSingleTop = true
                    restoreState = false
                }
            }
            HomeDashboardScreen(
                state = state,
                onOpenUnit = { navController.navigate(Routes.unit(it)) },
                onOpenCurriculum = { openTopTab(Routes.CURRICULUM) },
                onOpenGames = { openTopTab(Routes.GAMES) },
                onOpenReview = { openTopTab(Routes.REVIEW) },
                onOpenListeningStudio = { navController.navigate(Routes.listening()) },
                onOpenStarters = { navController.navigate(Routes.STARTERS) },
                onOpenCutouts = { navController.navigate(Routes.CUTOUTS) },
                onOpenProgress = { openTopTab(Routes.PROGRESS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenCheckpoint = { navController.navigate(Routes.checkpoint(it)) },
                onOpenProfiles = { navController.navigate(Routes.PROFILES) },
                onOpenSeriesLibrary = { navController.navigate(Routes.SERIES_LIBRARY) },
            )
        }

        composable(Routes.SERIES_LIBRARY) {
            LearningSeriesLibraryScreen(
                catalogState = seriesCatalogState,
                activeManifestPath = state.settings.activeLearningManifestPath,
                onBack = { navController.popBackStack() },
                onOpenAvailableLevel = { level: LearningBookLevel ->
                    level.currentContentManifest?.let(viewModel::selectLearningPack)
                    navController.navigate(Routes.CURRICULUM) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(Routes.CURRICULUM) {
            CurriculumMapScreen(
                state = state,
                onOpenUnit = { navController.navigate(Routes.unit(it)) },
                onOpenCheckpoint = { navController.navigate(Routes.checkpoint(it)) },
                onOpenStarters = { navController.navigate(Routes.STARTERS) },
                onOpenCutouts = { navController.navigate(Routes.CUTOUTS) },
            )
        }

        composable(Routes.GAMES) {
            GameHubScreen(
                state = state,
                gamesLockedUntilLesson = state.isGamesLockedToday(),
                onLaunchGame = { type, unitId ->
                    navController.navigate(Routes.gamePlay(type, unitId))
                },
            )
        }

        composable(Routes.REVIEW) {
            ReviewCenterScreen(
                state = state,
                onPlayAudio = viewModel::playAudio,
                onPlaySfx = viewModel::playSfx,
                onAnswerEvaluated = viewModel::recordExerciseAnswer,
                onRecordReviewSession = { correct, total ->
                    viewModel.recordAssessment("review_center", "EXERCISE", "مرور هوشمند", correct, total)
                },
            )
        }

        composable(Routes.PROGRESS) {
            ProgressAndAchievementsScreen(
                state = state,
            )
        }

        composable(
            route = Routes.UNIT_OVERVIEW,
            arguments = listOf(navArgument("unitId") { type = NavType.StringType }),
        ) { entry ->
            val unitId = entry.arguments?.getString("unitId") ?: "welcome"
            val unit = state.unlockedUnits.firstOrNull { it.id == unitId } ?: state.unlockedUnits.firstOrNull()
            if (unit != null) {
                UnitOverviewScreen(
                    unit = unit,
                    state = state,
                    onBack = { navController.popBackStack() },
                    onOpenLesson = { lessonId -> navController.navigate(Routes.lesson(unit.id, lessonId)) },
                    onOpenVocabulary = { navController.navigate(Routes.vocab(unit.id)) },
                    onOpenExercises = { navController.navigate(Routes.exercises(unit.id, extra = false)) },
                    onOpenExtraPractice = { navController.navigate(Routes.exercises(unit.id, extra = true)) },
                    onOpenListeningStudio = { navController.navigate(Routes.listening(unit.id)) },
                    onOpenUnitGame = { g -> navController.navigate(Routes.gamePlay(g, unit.id)) },
                )
            }
        }

        composable(
            route = Routes.LESSON,
            arguments = listOf(
                navArgument("unitId") { type = NavType.StringType },
                navArgument("lessonId") { type = NavType.StringType },
            ),
        ) { entry ->
            val unitId = entry.arguments?.getString("unitId") ?: "welcome"
            val lessonId = entry.arguments?.getString("lessonId") ?: ""
            val unit = state.unlockedUnits.firstOrNull { it.id == unitId } ?: state.unlockedUnits.firstOrNull()
            val lesson = unit?.lessons?.firstOrNull { it.id == lessonId } ?: unit?.lessons?.firstOrNull()
            if (unit != null && lesson != null) {
                LessonScreen(
                    unit = unit,
                    lesson = lesson,
                    onBack = { navController.popBackStack() },
                    onPlayAudio = viewModel::playAudio,
                    onCompleteLesson = { score -> viewModel.recordLessonComplete(unit.id, lesson.id, score) },
                    onGoToExercises = { navController.navigate(Routes.exercises(unit.id, extra = false)) },
                )
            }
        }

        composable(
            route = Routes.VOCAB,
            arguments = listOf(navArgument("unitId") { type = NavType.StringType }),
        ) { entry ->
            val unitId = entry.arguments?.getString("unitId") ?: "welcome"
            val unit = state.unlockedUnits.firstOrNull { it.id == unitId } ?: state.unlockedUnits.firstOrNull()
            if (unit != null) {
                VocabularyExplorerScreen(
                    unit = unit,
                    state = state,
                    onBack = { navController.popBackStack() },
                    onPlayAudio = viewModel::playAudio,
                    onToggleFavorite = { vocabId -> viewModel.toggleFavoriteVocab(vocabId, unit.id) },
                    onMarkReview = { vocabId, known -> viewModel.recordVocabReview(vocabId, unit.id, known) },
                )
            }
        }

        composable(
            route = Routes.EXERCISES,
            arguments = listOf(
                navArgument("unitId") { type = NavType.StringType },
                navArgument("extra") { type = NavType.BoolType },
            ),
        ) { entry ->
            val unitId = entry.arguments?.getString("unitId") ?: "welcome"
            val extra = entry.arguments?.getBoolean("extra") ?: false
            val unit = state.unlockedUnits.firstOrNull { it.id == unitId } ?: state.unlockedUnits.firstOrNull()
            if (unit != null) {
                val list = remember(unit.id, extra) {
                    if (extra) {
                        CustomExerciseGenerator.generateExtraDrill(unit = unit, count = 8, seed = kotlin.random.Random.nextLong())
                    } else {
                        unit.exercises
                    }
                }
                ExerciseRunnerScreen(
                    titleFa = if (extra) "تمرین اضافه: ${unit.titleFa}" else "تمرین‌ها: ${unit.titleFa}",
                    titleEn = if (extra) "Extra Practice: ${unit.titleEn}" else "Exercises: ${unit.titleEn}",
                    exercises = list,
                    allVocab = state.allVocab,
                    learningSeriesLabel = learningPackDisplayName(state.curriculum?.manifest?.referenceBook),
                    onBack = { navController.popBackStack() },
                    onPlayAudio = viewModel::playAudio,
                    onPlaySfx = viewModel::playSfx,
                    onAnswerEvaluated = viewModel::recordExerciseAnswer,
                    onFinished = { correct, total ->
                        viewModel.recordAssessment(
                            assessmentId = if (extra) "${unit.id}_extra" else "${unit.id}_ex",
                            assessmentType = "EXERCISE",
                            titleFa = unit.titleFa,
                            correct = correct,
                            total = total,
                        )
                    },
                )
            }
        }

        composable(
            route = Routes.GAME_PLAY,
            arguments = listOf(
                navArgument("gameType") { type = NavType.StringType },
                navArgument("unitId") { type = NavType.StringType },
            ),
        ) { entry ->
            val rawType = entry.arguments?.getString("gameType") ?: EducationalGameType.WORD_QUEST.name
            val gameType = runCatching { EducationalGameType.valueOf(rawType) }.getOrDefault(EducationalGameType.WORD_QUEST)
            val unitId = entry.arguments?.getString("unitId") ?: "welcome"
            val unit = state.unlockedUnits.firstOrNull { it.id == unitId } ?: state.unlockedUnits.firstOrNull()
            if (unit != null) {
                GamePlayScreen(
                    gameType = gameType,
                    unit = unit,
                    onBack = { navController.popBackStack() },
                    onPlayAudio = viewModel::playAudio,
                    onPlaySfx = viewModel::playSfx,
                    onGameComplete = { score, total -> viewModel.recordGameComplete(gameType, unit.id, score, total) },
                )
            }
        }

        composable(
            route = Routes.LISTENING_STUDIO,
            arguments = listOf(navArgument("unitId") { type = NavType.StringType }),
        ) { entry ->
            val unitId = entry.arguments?.getString("unitId")
            ListeningSpeakingScreen(
                state = state,
                initialUnitId = unitId,
                onBack = { navController.popBackStack() },
                onPlayAudio = viewModel::playAudio,
            )
        }

        composable(
            route = Routes.CHECKPOINT,
            arguments = listOf(navArgument("checkpointId") { type = NavType.StringType }),
        ) { entry ->
            val cpId = entry.arguments?.getString("checkpointId") ?: "checkpoint_01"
            CheckpointScreen(
                checkpoints = state.curriculum?.checkpoints ?: emptyList(),
                initialCheckpointId = cpId,
                allVocab = state.allVocab,
                onBack = { navController.popBackStack() },
                onPlayAudio = viewModel::playAudio,
                onPlaySfx = viewModel::playSfx,
                onAnswerEvaluated = viewModel::recordExerciseAnswer,
                onCheckpointFinished = { id, titleFa, correct, total ->
                    viewModel.recordAssessment(id, "CHECKPOINT", titleFa, correct, total)
                },
            )
        }

        composable(Routes.STARTERS) {
            CambridgeStartersScreen(
                content = state.curriculum?.starters,
                allVocab = state.allVocab,
                onBack = { navController.popBackStack() },
                onPlayAudio = viewModel::playAudio,
                onPlaySfx = viewModel::playSfx,
                onAnswerEvaluated = viewModel::recordExerciseAnswer,
                onStartersCompleted = { correct, total ->
                    viewModel.recordAssessment("starters", "STARTERS", "تمرین کمبریج استارترز", correct, total)
                },
            )
        }

        composable(Routes.CUTOUTS) {
            CutoutsPrintablesScreen(
                catalog = state.curriculum?.cutouts,
                learningSeriesLabel = learningPackDisplayName(state.curriculum?.manifest?.referenceBook).orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSetLanguage = viewModel::setLanguage,
                onSetTheme = viewModel::setThemeMode,
                onSetSound = viewModel::setSoundEnabled,
                onSetReduceMotion = viewModel::setReduceMotion,
                onSetTextScale = viewModel::setTextScale,
                onSetDailyGoal = viewModel::setDailyGoalMinutes,
                onResetProgress = viewModel::resetActiveProfileProgress,
                onOpenProfiles = { navController.navigate(Routes.PROFILES) },
                onOpenParentArea = { navController.navigate(Routes.PARENT_AREA) },
                onOpenFeedback = { navController.navigate(Routes.FEEDBACK_REPORT) },
                onOpenAppUpdate = { navController.navigate(Routes.APP_UPDATE) },
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
            )
        }

        composable(Routes.PROFILES) {
            ProfilesScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onCreateProfile = viewModel::createProfile,
                onUpdateProfile = viewModel::updateProfile,
                onSwitchProfile = viewModel::switchProfile,
                onDeleteProfile = viewModel::deleteProfile,
            )
        }

        composable(Routes.PARENT_AREA) {
            ParentAreaScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onCreateProfile = viewModel::createProfile,
                onUpdateProfile = viewModel::updateProfile,
                onSwitchProfile = viewModel::switchProfile,
                onDeleteProfile = viewModel::deleteProfile,
                onResetProfileProgress = viewModel::resetProfileProgress,
                onSetParentPin = viewModel::setParentPin,
                onClearParentPin = viewModel::clearParentPin,
                onSetDailyTimeLimit = viewModel::setDailyTimeLimitMinutes,
                onSetQuietHours = viewModel::setQuietHours,
                onSetLockGamesUntilLesson = viewModel::setLockGamesUntilDailyLesson,
                onSetMaxUnlockedUnitOrder = viewModel::setMaxUnlockedUnitOrder,
                onOpenFeedback = { navController.navigate(Routes.FEEDBACK_REPORT) },
                onOpenAppUpdate = { navController.navigate(Routes.APP_UPDATE) },
            )
        }

        composable(Routes.FEEDBACK_REPORT) {
            PrivateFeedbackScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSubmitReport = viewModel::submitPrivateFeedback,
                onRetryReport = viewModel::retryFeedbackReport,
                onDeleteReport = viewModel::deleteFeedbackReport,
            )
        }

        composable(Routes.APP_UPDATE) {
            AppUpdateScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.ABOUT) {
            AboutScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}
