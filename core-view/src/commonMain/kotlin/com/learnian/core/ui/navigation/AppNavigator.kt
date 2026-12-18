package com.learnian.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember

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
    fun toMainApp(tab: AppRoute.MainApp = AppRoute.MainApp.Home) = replaceWith(tab)

    /** Hard reset to the home tab (logout, deep-link recovery). */
    fun toHome() = resetTo(AppRoute.MainApp.Home)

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
    fun toWordReview(wordId: String? = null) = navigateTo(AppRoute.WordReview(wordId))

    /** Opens the in-depth detail of [wordId]. */
    fun toWordDetail(wordId: String) = navigateTo(AppRoute.WordDetail(wordId))

    /** Opens the daily vocabulary quiz. */
    fun toQuiz() = navigateTo(AppRoute.Quiz)

    /** Opens the detail/enrollment screen of a learning package. */
    fun toPackageDetails(packageId: String) = navigateTo(AppRoute.PackageDetails(packageId))

    /** Opens the study settings of a learning package. */
    fun toPackageSettings(packageId: String) = navigateTo(AppRoute.PackageSettings(packageId))
}

/** Creates and remembers the application [AppNavigator] bound to the composition. */
@Composable
fun rememberAppNavigator(initialRoute: AppRoute = AppRoute.Splash): AppNavigator {
    val controller = rememberNavController(initialRoute)
    return remember(controller) { AppNavigator(controller) }
}