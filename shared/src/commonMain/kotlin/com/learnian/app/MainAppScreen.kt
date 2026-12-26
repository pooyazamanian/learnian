package com.learnian.app

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.bottombar.ClayBottomBar
import com.learnian.core.ui.component.bottombar.ClayBottomNavItem
import com.learnian.core.ui.component.image.BaseImage
import com.learnian.core.ui.component.scaffold.ClayScaffold
import com.learnian.core.ui.component.sidebar.ClaySidebar
import com.learnian.core.ui.component.sidebar.ClaySidebarItem
import com.learnian.core.ui.component.topbar.ClayTopBar
import com.learnian.core.ui.navigation.AppRoute
import com.learnian.core.ui.navigation.PlatformBackHandler
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.account
import com.learnian.core.view.resources.amar
import com.learnian.core.view.resources.app_name
import com.learnian.core.view.resources.cards
import com.learnian.core.view.resources.home
import com.learnian.core.view.resources.ic_learnian_logo
import com.learnian.core.view.resources.learn
import com.learnian.core.view.resources.nav_home
import com.learnian.core.view.resources.nav_learn
import com.learnian.core.view.resources.nav_profile
import com.learnian.core.view.resources.nav_review
import com.learnian.core.view.resources.nav_stats
import com.learnian.core.view.resources.topbar_logo_desc
import com.learnian.home.presentation.ui.HomeScreen
import com.learnian.learning.presentation.ui.LearningScreen
import com.learnian.profile.presentation.ui.ProfileScreen
import com.learnian.review.presentation.ui.ReviewHubScreen
import com.learnian.stats.presentation.ui.StatsScreen
import com.learnian.ui.base.LocalScreenVisible
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Bottom Navigation Tabs definition with localized title resources.
 */
enum class MainBottomTab(
    val titleRes: StringResource,
    val icon: DrawableResource,
    val route: AppRoute.MainApp,
) {
    Home(
        titleRes = Res.string.nav_home,
        icon = Res.drawable.home,
        route = AppRoute.MainApp.Home,
    ),
    Services(
        titleRes = Res.string.nav_learn,
        icon = Res.drawable.learn,
        route = AppRoute.MainApp.Services,
    ),
    Wallet(
        titleRes = Res.string.nav_review,
        icon = Res.drawable.cards,
        route = AppRoute.MainApp.Wallet,
    ),
    Profile(
        titleRes = Res.string.nav_stats,
        icon = Res.drawable.amar,
        route = AppRoute.MainApp.Profile,
    ),
    Settings(
        titleRes = Res.string.nav_profile,
        icon = Res.drawable.account,
        route = AppRoute.MainApp.Settings,
    ),
}

/**
 * MainApp container hosting:
 * - Floating Bars layout:
 *   - Mobile Portrait: Floating [ClayBottomBar] + Floating [ClayTopBar] over the content canvas,
 *     allowing screens to scroll underneath both bars.
 *   - Tablet / Landscape / Desktop: Solid flat [ClaySidebar] docked on Start edge
 *     (Right for Persian RTL, Left for English LTR), with [ClayTopBar] floating over content.
 * - Swipeable [HorizontalPager] for smooth tab transitions.
 */
@Composable
fun MainAppScreen(
    modifier: Modifier = Modifier,
    initialRoute: AppRoute.MainApp = AppRoute.MainApp.Home,
    isForeground: Boolean = true,
    onTabChanged: ((AppRoute.MainApp) -> Unit)? = null,
    onNavigateToRoute: ((AppRoute) -> Unit)? = null,
    onCheckUpdate: ((onUpToDate: () -> Unit) -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
) {
    val tabs = remember { MainBottomTab.entries }
    val initialIndex = remember(initialRoute) {
        tabs.indexOfFirst { it.route == initialRoute }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialIndex,
    ) { tabs.size }
    val coroutineScope = rememberCoroutineScope()

    // Keep the navigator's active tab synchronized whenever the user settles on a page.
    LaunchedEffect(pagerState.settledPage) {
        onTabChanged?.invoke(tabs[pagerState.settledPage].route)
    }

    // Sync pager if initialRoute changes externally (e.g. explicit reset to a tab).
    LaunchedEffect(initialRoute) {
        val targetIndex = tabs.indexOfFirst { it.route == initialRoute }
        if ((targetIndex >= 0) && (targetIndex != pagerState.currentPage)) {
            pagerState.animateScrollToPage(targetIndex)
        }
    }

    val homeIndex = remember(tabs) { tabs.indexOfFirst { it.route == AppRoute.MainApp.Home }.coerceAtLeast(0) }
    val navigateToHomeTab: () -> Unit = {
        onTabChanged?.invoke(AppRoute.MainApp.Home)
        if (pagerState.currentPage != homeIndex) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(
                    page = homeIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    val openInnerRoute: (AppRoute) -> Unit = { destination ->
        // Persist the currently selected tab before pushing any inner screen so back returns here.
        onTabChanged?.invoke(tabs[pagerState.currentPage].route)
        onNavigateToRoute?.invoke(destination)
    }

    // Back from any secondary tab returns to Home; on Home the system handles back.
    PlatformBackHandler(enabled = isForeground && pagerState.currentPage != homeIndex) {
        navigateToHomeTab()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp || (maxWidth > maxHeight && maxWidth >= 480.dp)

        ClayScaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                ClayTopBar(
                    flat = isExpanded,
                    showLogo = !isExpanded,
                    title = if (isExpanded) stringResource(tabs[pagerState.currentPage].titleRes) else null,
                    onLogoClick = navigateToHomeTab,
                    onProfileClick = {
                        val settingsIndex = tabs.indexOf(MainBottomTab.Settings)
                        if (settingsIndex >= 0) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    page = settingsIndex,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = if (!isExpanded) {
                {
                    ClayBottomBar {
                        tabs.forEachIndexed { index, tab ->
                            ClayBottomNavItem(
                                selected = pagerState.currentPage == index,
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(
                                            page = index,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow,
                                            ),
                                        )
                                    }
                                },
                                icon = tab.icon,
                                label = stringResource(tab.titleRes),
                            )
                        }
                    }
                }
            } else null,
            sidebar = if (isExpanded) {
                {
                    ClaySidebar(
                        width = 240.dp,
                        header = {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(AppCorners.Medium))
                                    .clickable(onClick = navigateToHomeTab)
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                BaseImage(
                                    resource = Res.drawable.ic_learnian_logo,
                                    contentDescription = stringResource(Res.string.topbar_logo_desc),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                )
                                Text(
                                    text = stringResource(Res.string.app_name),
                                    style = AppTypography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                    ),
                                    color = ClayTheme.colors.textPrimary,
                                )
                            }
                        },
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            ClaySidebarItem(
                                selected = pagerState.currentPage == index,
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(
                                            page = index,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow,
                                            ),
                                        )
                                    }
                                },
                                icon = tab.icon,
                                label = stringResource(tab.titleRes),
                            )
                        }
                    }
                }
            } else null,
        ) { contentPadding ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .then(if (isExpanded) Modifier.widthIn(max = 840.dp) else Modifier)
                        .fillMaxWidth(),
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        beyondViewportPageCount = 1,
                        verticalAlignment = Alignment.Top,
                    ) { pageIndex ->
                        val isPageVisible = isForeground && pagerState.currentPage == pageIndex
                        CompositionLocalProvider(LocalScreenVisible provides isPageVisible) {
                        when (tabs[pageIndex]) {
                            MainBottomTab.Home -> HomeScreen(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = contentPadding,
                                onNavigateToReview = {
                                    // Start today's review flow: the screen reads
                                    // the server queue and walks the cards.
                                    openInnerRoute(AppRoute.WordReview())
                                },
                                onNavigateToQuiz = {
                                    openInnerRoute(AppRoute.Quiz())
                                },
                            )
                            MainBottomTab.Services -> LearningScreen(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = contentPadding,
                                onOpenPackage = { packageId ->
                                    openInnerRoute(AppRoute.PackageDetails(packageId))
                                },
                                onOpenPackageSettings = { packageId ->
                                    openInnerRoute(AppRoute.PackageDetails(packageId))
                                },
                                onStartStudy = {
                                    openInnerRoute(AppRoute.Quiz())
                                },
                            )
                            MainBottomTab.Wallet -> ReviewHubScreen(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = contentPadding,
                                onNavigateToWordDetail = { wordId ->
                                    openInnerRoute(AppRoute.WordDetail(wordId))
                                },
                                onStartReview = { wordId ->
                                    openInnerRoute(
                                        AppRoute.WordReview(wordId = wordId, freeBrowse = true),
                                    )
                                },
                                onStartSavedReview = {
                                    openInnerRoute(
                                        AppRoute.WordReview(freeBrowse = true, scope = "saved"),
                                    )
                                },
                                onStartFreeBrowse = {
                                    openInnerRoute(
                                        AppRoute.WordReview(freeBrowse = true),
                                    )
                                },
                                onStartSavedQuiz = {
                                    openInnerRoute(AppRoute.Quiz(source = "saved"))
                                },
                                onOpenLearningPacks = {
                                    val learnIndex = tabs.indexOf(MainBottomTab.Services)
                                    if (learnIndex >= 0) {
                                        onTabChanged?.invoke(AppRoute.MainApp.Services)
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(learnIndex)
                                        }
                                    }
                                },
                            )
                            MainBottomTab.Profile -> StatsScreen(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = contentPadding,
                            )
                            MainBottomTab.Settings -> ProfileScreen(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = contentPadding,
                                onLoggedOut = { onLogout?.invoke() },
                                onCheckUpdate = onCheckUpdate,
                                onOpenWidgets = { openInnerRoute(AppRoute.Widgets) },
                            )
                        }
                        }
                    }
                }
            }
        }
    }
}
