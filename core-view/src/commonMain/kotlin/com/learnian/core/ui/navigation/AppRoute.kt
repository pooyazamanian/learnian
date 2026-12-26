package com.learnian.core.ui.navigation

/**
 * Unified, type-safe application navigation graph rendered by [AnimatedNavHost].
 *
 * The graph is intentionally shallow: one root stack hosts the splash, the
 * onboarding/auth funnel, the tab shell ([MainApp]) and every pushed detail screen.
 *
 * - [Splash]: cold-start gate, replaced and never re-entered.
 * - [MainApp]: tab shell; the tabs themselves are paged inside the shell.
 * - [Intro] / [Auth]: onboarding funnel, entered with `replaceWith` so back
 *   never returns to a finished step.
 * - Pushed screens ([WordReview], [WordDetail], [Quiz], [PackageDetails],
 *   [PackageSettings]): opened with `navigateTo` and closed with `back`.
 */
sealed class AppRoute {

    /** Cold-start gate; renders the brand splash and then replaces itself. */
    data object Splash : AppRoute()

    /** Tab shell: bottom bar on phones, sidebar on tablets/desktop. */
    sealed class MainApp : AppRoute() {
        data object Home : MainApp()
        data object Services : MainApp()
        data object Wallet : MainApp()
        data object Profile : MainApp()
        data object Settings : MainApp()
    }

    /** Onboarding intro funnel. */
    sealed class Intro : AppRoute() {
        data object Welcome : Intro()
        data object Features : Intro()
        data object GetStarted : Intro()
    }

    /** Phone + OTP authentication funnel. */
    sealed class Auth : AppRoute() {
        data object PhoneInput : Auth()
        data object OtpVerify : Auth()
        data object Register : Auth()
    }

    /**
     * Daily review session. With no [wordId] the screen follows today's server
     * queue; a [wordId] opens that one server word (e.g. from the review hub).
     * There is no placeholder id, because the server would answer it with 404.
     */
    data class WordReview(
        val wordId: String? = null,
        val freeBrowse: Boolean = false,
        val deckId: String? = null,
        val scope: String? = null,
    ) : AppRoute()

    /** In-depth word detail pushed from the review hub or a review card. */
    data class WordDetail(val wordId: String) : AppRoute()

    /** Vocabulary quiz (`source`: `"enrolled"` or `"saved"`). */
    data class Quiz(
        val source: String = "enrolled",
        val deckId: String? = null,
    ) : AppRoute()

    /** Learning package detail (enrollment) and its study settings. */
    data class PackageDetails(val packageId: String) : AppRoute()

    /** Multiplatform home-screen widgets gallery and pinning screen. */
    data object Widgets : AppRoute()
}

/** Typed route predicates used for matching, analytics and back decisions. */
val AppRoute.isSplash: Boolean get() = this is AppRoute.Splash

/** `true` while the tab shell (the app root after login) is showing. */
val AppRoute.isMainApp: Boolean get() = this is AppRoute.MainApp

/** `true` inside the onboarding funnel. */
val AppRoute.isIntro: Boolean get() = this is AppRoute.Intro

/** `true` inside the authentication funnel. */
val AppRoute.isAuth: Boolean get() = this is AppRoute.Auth

/** `true` while a single-word review session is open. */
val AppRoute.isWordReview: Boolean get() = this is AppRoute.WordReview

/** `true` while the in-depth word detail is open. */
val AppRoute.isWordDetail: Boolean get() = this is AppRoute.WordDetail

/** `true` while the daily quiz is open. */
val AppRoute.isQuiz: Boolean get() = this is AppRoute.Quiz

/** `true` while a learning package detail is open. */
val AppRoute.isPackageDetails: Boolean get() = this is AppRoute.PackageDetails

/** `true` while the home-screen widget gallery is open. */
val AppRoute.isWidgets: Boolean get() = this is AppRoute.Widgets