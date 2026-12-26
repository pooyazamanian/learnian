package com.learnian.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.learnian.app.di.initKoin
import com.learnian.app.notification.PushTokenBridge
import com.learnian.app.viewmodel.AppThemeViewModel
import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.auth.domain.usecase.RestoreSessionUseCase
import com.learnian.auth.presentation.ui.AuthScreen
import com.learnian.core.network.notification.PushNotificationManager
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.version.AppVersionApi
import com.learnian.core.network.version.VersionCheckDto
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.system.analytics.AnalyticsUserProperty
import com.learnian.core.ui.navigation.AnimatedNavHost
import com.learnian.core.ui.navigation.AppRoute
import com.learnian.core.ui.navigation.PlatformBackHandler
import com.learnian.core.ui.navigation.appRouteTransitionSpec
import com.learnian.core.ui.navigation.isAuth
import com.learnian.core.ui.navigation.isIntro
import com.learnian.core.ui.navigation.isMainApp
import com.learnian.core.ui.navigation.isSplash
import com.learnian.core.ui.navigation.rememberAppNavigator
import com.learnian.core.ui.theme.AppPlatformTheme
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.view.resources.Res as CoreRes
import com.learnian.core.view.resources.auth_title
import com.learnian.core.view.resources.intro_title
import com.learnian.intro.domain.usecase.CheckIntroCompletedUseCase
import com.learnian.intro.presentation.ui.IntroScreen
import com.learnian.learning.presentation.ui.PackageDetailsScreen
import com.learnian.quiz.presentation.ui.QuizScreen
import com.learnian.review.presentation.ui.WordDetailScreen
import com.learnian.review.presentation.ui.WordReviewScreen
import com.learnian.splash.presentation.ui.SplashScreen
import com.learnian.widget.presentation.ui.WidgetGalleryScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinContext
import org.koin.compose.viewmodel.koinViewModel
import org.koin.mp.KoinPlatform

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    if (KoinPlatform.getKoinOrNull() == null) {
        initKoin()
    }

    KoinContext {
        val themeViewModel: AppThemeViewModel = koinViewModel()
        val userSettings by themeViewModel.userSettings.collectAsState()
        val navigator = rememberAppNavigator(AppRoute.Splash)
        val currentRoute = navigator.currentRoute
        val appScope = rememberCoroutineScope()

        // Single reusable update check (runs silently on launch; also callable from Settings).
        var pendingUpdate by remember { mutableStateOf<VersionCheckDto?>(null) }
        val runVersionCheck: ((onUpToDate: () -> Unit) -> Unit) = { onUpToDate ->
            appScope.launch {
                val api: AppVersionApi = KoinPlatform.getKoin().get()
                api.checkVersion().onSuccess { result ->
                    if (result.hasUpdate) {
                        pendingUpdate = result
                        Analytics.track(
                            AnalyticsEvent.UpdatePromptShown(
                                latestVersionCode = result.latestVersionCode ?: 0,
                                required = result.isUpdateRequired,
                            ),
                        )
                    } else {
                        onUpToDate()
                    }
                }
            }
        }
        LaunchedEffect(Unit) {
            Analytics.track(AnalyticsEvent.AppOpened())
            runVersionCheck {}
        }
        LaunchedEffect(userSettings.language, userSettings.themeMode) {
            Analytics.setUserProperty(AnalyticsUserProperty.APP_LANGUAGE, userSettings.language.name.lowercase())
            Analytics.setUserProperty(AnalyticsUserProperty.THEME_MODE, userSettings.themeMode.name.lowercase())
        }

        // Terminal auth failures (401 with an unusable refresh token) reset the whole stack to
        // the login funnel. The network layer only clears the token and emits; navigation lives here.
        var sessionExpired by remember { mutableStateOf(false) }
        SessionExpiryEffect(
            onExpired = {
                appScope.launch {
                    runCatching { KoinPlatform.getKoin().get<KtorClientWrapper>().clearCache() }
                }
                val route = navigator.currentRoute
                if (!route.isSplash && !route.isIntro && !route.isAuth) {
                    Analytics.track(AnalyticsEvent.SessionExpired)
                    sessionExpired = true
                    navigator.toAuthRoot()
                }
            },
        )
        // Verify & sync the device's FCM token with the backend whenever the user is signed in.
        val pushToken by PushTokenBridge.token.collectAsState()
        val isSignedInRoute = !currentRoute.isSplash && !currentRoute.isIntro && !currentRoute.isAuth
        LaunchedEffect(isSignedInRoute, pushToken) {
            if (isSignedInRoute) {
                runCatching {
                    KoinPlatform.getKoin().get<PushNotificationManager>().verifyAndSyncWithServer()
                }
            }
        }

        // The notice belongs to the auth funnel: clear it as soon as the user is signed in again.
        LaunchedEffect(currentRoute) {
            if (!currentRoute.isAuth) sessionExpired = false
            val screenName = currentRoute::class.simpleName ?: "Unknown"
            Analytics.trackScreen(screenName, screenName)
        }

        AppPlatformTheme(userSettings = userSettings) {
            // System back pops the stack instead of finishing the activity.
            PlatformBackHandler(enabled = navigator.canGoBack) { navigator.back() }

            AnimatedNavHost(
                currentRoute = currentRoute,
                transitionSpec = appRouteTransitionSpec,
                modifier = Modifier.fillMaxSize(),
            ) { route ->
                Scaffold(
                    modifier = Modifier
                        .background(

                                SolidColor(ClayTheme.colors.background)

                        )
                        .imePadding()
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .statusBarsPadding()
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = Color.Transparent,
                ) {
                    when (route) {
                        is AppRoute.Splash -> {
                            SplashScreen(
                                onSplashFinished = {
                                    appScope.launch {
                                        val koin = KoinPlatform.getKoin()
                                        val checkIntroUseCase: CheckIntroCompletedUseCase = koin.get()
                                        val isCompleted = checkIntroUseCase()
                                        if (!isCompleted) {
                                            navigator.toIntro()
                                        } else {
                                            // A token the backend still accepts skips the login funnel;
                                            // an absent or unusable token sends the user to sign in.
                                            val restoreSessionUseCase: RestoreSessionUseCase = koin.get()
                                            val session = restoreSessionUseCase()
                                            if (session != null) {
                                                if (session.userId.isNotBlank()) {
                                                    Analytics.setUserId(session.userId)
                                                }
                                                navigator.toMainApp()
                                            } else {
                                                navigator.toAuth()
                                            }
                                        }
                                    }
                                },
                            )
                        }

                        is AppRoute.Intro -> {
                            IntroScreen(
                                onCompleteIntro = {
                                    navigator.toAuth()
                                },
                            )
                        }

                        is AppRoute.Auth -> {
                            AuthScreen(
                                onAuthSuccess = {
                                    navigator.toMainApp()
                                },
                                sessionExpired = sessionExpired,
                            )
                        }

                        is AppRoute.WordReview -> {
                            WordReviewScreen(
                                wordId = route.wordId,
                                freeBrowse = route.freeBrowse,
                                deckId = route.deckId,
                                scope = route.scope,
                                onBackClick = { navigator.back() },
                                onNavigateToWordDetail = { wordId ->
                                    navigator.toWordDetail(wordId)
                                },
                            )
                        }

                        is AppRoute.WordDetail -> {
                            WordDetailScreen(
                                wordId = route.wordId,
                                onBackClick = { navigator.back() },
                            )
                        }

                        is AppRoute.Quiz -> {
                            QuizScreen(
                                source = route.source,
                                deckId = route.deckId,
                                onBackClick = { navigator.back() },
                            )
                        }

                        is AppRoute.PackageDetails -> {
                            PackageDetailsScreen(
                                packageId = route.packageId,
                                onBackClick = { navigator.back() },
                                onStartPackageQuiz = { pkgId ->
                                    navigator.toQuiz(source = "enrolled", deckId = pkgId)
                                },
                            )
                        }

                        is AppRoute.Widgets -> {
                            WidgetGalleryScreen(
                                onBackClick = { navigator.back() },
                            )
                        }

                        is AppRoute.MainApp -> {
                            // Root Pull-To-Refresh animation structure active across all app sections
                            var isRefreshing by remember { mutableStateOf(false) }
                            val coroutineScope = rememberCoroutineScope()

                            PullToRefreshBox(
                                isRefreshing = isRefreshing,
                                onRefresh = {
                                    coroutineScope.launch {
                                        isRefreshing = true
                                        delay(1000)
                                        isRefreshing = false
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                val restoredTab = remember(route) { navigator.activeMainTab }
                                MainAppScreen(
                                    initialRoute = restoredTab,
                                    // Disabled while a pushed screen is entering on top.
                                    isForeground = currentRoute.isMainApp,
                                    onTabChanged = { tab ->
                                        navigator.selectMainTab(tab)
                                    },
                                    onNavigateToRoute = { destination ->
                                        navigator.navigateTo(destination)
                                    },
                                    onCheckUpdate = { onUpToDate ->
                                        runVersionCheck(onUpToDate)
                                    },
                                    onLogout = {
                                        appScope.launch {
                                            val koin = KoinPlatform.getKoin()
                                            Analytics.track(AnalyticsEvent.LoggedOut)
                                            Analytics.reset()
                                            runCatching {
                                                koin.get<PushNotificationManager>().onLogout()
                                            }
                                            val authRepository: AuthRepository = koin.get()
                                            runCatching { koin.get<KtorClientWrapper>().clearCache() }
                                            runCatching { authRepository.logout() }
                                            navigator.toAuthRoot()
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            pendingUpdate?.let { update ->
                AppUpdateBottomSheet(
                    info = update,
                    onDismiss = { pendingUpdate = null },
                )
            }
        }
    }
}
