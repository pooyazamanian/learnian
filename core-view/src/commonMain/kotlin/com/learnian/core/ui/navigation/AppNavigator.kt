package com.learnian.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Typed, comprehensive navigation API for the whole application.
 *
 * Screens never build routes by hand; `:shared` (the composition root) owns the
 * [AppNavigator] and passes plain callbacks down to feature modules. Keeping every
 * destination here means a route can be renamed without touching a feature module,
 * and back behaviour stays identical on Android and iOS.
 */
@Stable
class AppNavigator(private val controller: NavController<AppRoute>) {

    /** Destination currently on top of the stack. */
    val currentRoute: AppRoute get() = controller.currentRoute

    /** Active tab inside [AppRoute.MainApp], preserved while inner routes are pushed and popped. */
    var activeMainTab: AppRoute.MainApp by mutableStateOf(AppRoute.MainApp.Home)
        private set

    /** Records the currently visible main tab without mutating the root navigation stack. */
    fun selectMainTab(tab: AppRoute.MainApp) {
        activeMainTab = tab
    }

    /** `true` when the platform back gesture/shortcut can pop a screen. */
    val canGoBack: Boolean get() = controller.canPop

    /** Number of destinations on the stack; used by tests and analytics. */
    val backStackDepth: Int get() = controller.depth

    /** Immutable snapshot of the current stack. */
    val backStack: List<AppRoute> get() = controller.stack

    /** Pops the current destination. Returns `false` when the root is showing. */
    fun back(): Boolean = controller.pop()

    /** Pushes any destination (the host only sees routes, not typed helpers). */
    fun navigateTo(route: AppRoute) = controller.navigate(route)

    /** Replaces the current destination without leaving a new back target. */
    fun replaceWith(route: AppRoute) = controller.replace(route)

    /** Clears the stack and starts over from [route]. */
    fun resetTo(route: AppRoute) = controller.resetTo(route)

    /** Pops back to the last destination matching [predicate]. */
    fun backTo(predicate: (AppRoute) -> Boolean): Boolean = controller.popTo(predicate)

    // ------------------------------------------------------------------
    // Cold start & onboarding funnel
    // ------------------------------------------------------------------

    /** Replaces the splash with the intro funnel. */
    fun toIntro() = replaceWith(AppRoute.Intro.Welcome)

    /** Replaces the intro with the phone authentication funnel. */
    fun toAuth() = replaceWith(AppRoute.Auth.PhoneInput)

    /** Enters the tab shell after a successful login. */
    fun toMainApp(tab: AppRoute.MainApp = AppRoute.MainApp.Home) {
        activeMainTab = tab
        replaceWith(tab)
    }

    /** Hard reset to the home tab (logout, deep-link recovery). */
    fun toHome() {
        activeMainTab = AppRoute.MainApp.Home
        resetTo(AppRoute.MainApp.Home)
    }

    /**
     * Hard reset back to the auth funnel, clearing the whole stack.
     * Used for terminal session failures (expired/invalid refresh token) and forced sign-out,
     * so back can never return to a screen holding stale user data.
     */
    fun toAuthRoot() = resetTo(AppRoute.Auth.PhoneInput)

    // ------------------------------------------------------------------
    // Pushed feature screens
    // ------------------------------------------------------------------

    /**
     * Opens the daily review session, or one word when [wordId] is given.
     */
    fun toWordReview(
        wordId: String? = null,
        deckId: String? = null,
        scope: String? = null,
    ) = navigateTo(AppRoute.WordReview(wordId = wordId, deckId = deckId, scope = scope))

    /** Opens the in-depth detail of [wordId]. */
    fun toWordDetail(wordId: String) = navigateTo(AppRoute.WordDetail(wordId))

    /** Opens the vocabulary quiz (default: enrolled words, or `"saved"`). */
    fun toQuiz(source: String = "enrolled", deckId: String? = null) =
        navigateTo(AppRoute.Quiz(source = source, deckId = deckId))

    /** Opens the detail/enrollment screen of a learning package. */
    fun toPackageDetails(packageId: String) = navigateTo(AppRoute.PackageDetails(packageId))

    /** Opens the multiplatform home-screen widgets gallery. */
    fun toWidgets() = navigateTo(AppRoute.Widgets)
}

/** Creates and remembers the application [AppNavigator] bound to the composition. */
@Composable
fun rememberAppNavigator(initialRoute: AppRoute = AppRoute.Splash): AppNavigator {
    val controller = rememberNavController(initialRoute)
    return remember(controller) { AppNavigator(controller) }
}