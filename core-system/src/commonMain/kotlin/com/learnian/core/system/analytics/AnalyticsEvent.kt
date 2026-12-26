package com.learnian.core.system.analytics

/**
 * User-level attributes attached to the active learner profile across all
 * registered analytics providers (Firebase, BigQuery, AdTrace, Metrix, etc.).
 */
enum class AnalyticsUserProperty(val key: String) {
    APP_LANGUAGE("app_language"),
    THEME_MODE("theme_mode"),
    PLAN_TIER("plan_tier"),
    CEFR_LEVEL("cefr_level"),
    PUSH_ENABLED("push_enabled"),
    STREAK_DAYS("streak_days"),
    STORE_CHANNEL("store_channel"),
    INSTALL_ABI("install_abi"),
    IDENTITY_HASH("identity_hash"),
    FIRST_LOGIN_TIME("first_login_time"),
}

/**
 * Strongly-typed catalog of product events, user funnels, and engagement metrics.
 *
 * Naming rules (compatible with Firebase Analytics, BigQuery, AdTrace, and Metrix):
 * - Event names are `snake_case`, ASCII, <= 40 characters.
 * - Parameter keys are `snake_case`, values are flat primitives (`String`, `Int`, `Long`, `Double`, `Boolean`).
 * - Never include PII (phone numbers, emails, raw tokens).
 */
sealed class AnalyticsEvent(
    val name: String,
    val params: Map<String, Any?> = emptyMap(),
) {
    // ------------------------------------------------------------------
    // App & Session Lifecycle
    // ------------------------------------------------------------------

    data class AppOpened(val source: String = "direct") : AnalyticsEvent(
        name = "app_opened",
        params = mapOf("source" to source),
    )

    data class FirstInstall(
        val storeChannel: String,
        val installAbi: String,
    ) : AnalyticsEvent(
        name = "first_install",
        params = mapOf(
            "store_channel" to storeChannel,
            "install_abi" to installAbi,
        ),
    )

    data class FirstLogin(
        val method: String = "phone_otp",
        val identityHash: String? = null,
    ) : AnalyticsEvent(
        name = "first_login",
        params = mapOf(
            "method" to method,
            "identity_hash" to identityHash,
        ),
    )

    data class ReturningLogin(
        val method: String = "phone_otp",
        val identityHash: String? = null,
    ) : AnalyticsEvent(
        name = "returning_login",
        params = mapOf(
            "method" to method,
            "identity_hash" to identityHash,
        ),
    )

    data object SessionExpired : AnalyticsEvent(name = "session_expired")

    data class UpdatePromptShown(
        val latestVersionCode: Int,
        val required: Boolean,
    ) : AnalyticsEvent(
        name = "update_prompt_shown",
        params = mapOf(
            "latest_version_code" to latestVersionCode,
            "required" to required,
        ),
    )

    // ------------------------------------------------------------------
    // Onboarding Funnel (Intro)
    // ------------------------------------------------------------------

    data class IntroSlideViewed(
        val slideIndex: Int,
        val totalSlides: Int,
    ) : AnalyticsEvent(
        name = "intro_slide_viewed",
        params = mapOf(
            "slide_index" to slideIndex,
            "total_slides" to totalSlides,
        ),
    )

    data class IntroCompleted(
        val skipped: Boolean,
        val toSignIn: Boolean,
    ) : AnalyticsEvent(
        name = "intro_completed",
        params = mapOf(
            "skipped" to skipped,
            "to_sign_in" to toSignIn,
        ),
    )

    // ------------------------------------------------------------------
    // Authentication Funnel
    // ------------------------------------------------------------------

    data class OtpRequested(val isResend: Boolean) : AnalyticsEvent(
        name = "auth_otp_requested",
        params = mapOf("is_resend" to isResend),
    )

    data class OtpRequestFailed(val isResend: Boolean) : AnalyticsEvent(
        name = "auth_otp_failed",
        params = mapOf("is_resend" to isResend),
    )

    data class AuthSucceeded(val method: String = "phone_otp") : AnalyticsEvent(
        name = "auth_succeeded",
        params = mapOf("method" to method),
    )

    data class AuthFailed(val method: String = "phone_otp") : AnalyticsEvent(
        name = "auth_failed",
        params = mapOf("method" to method),
    )

    data object LoggedOut : AnalyticsEvent(name = "auth_logged_out")

    // ------------------------------------------------------------------
    // Home Dashboard & CTAs
    // ------------------------------------------------------------------

    data class HomeDashboardLoaded(
        val dueCards: Int,
        val streakDays: Int,
        val totalPoints: Int,
        val reviewsToday: Int,
    ) : AnalyticsEvent(
        name = "home_dashboard_loaded",
        params = mapOf(
            "due_cards" to dueCards,
            "streak_days" to streakDays,
            "total_points" to totalPoints,
            "reviews_today" to reviewsToday,
        ),
    )

    data class HomeCtaClicked(val target: String) : AnalyticsEvent(
        name = "home_cta_clicked",
        params = mapOf("target" to target),
    )

    // ------------------------------------------------------------------
    // Learning Catalog & Deck Enrollment Funnel
    // ------------------------------------------------------------------

    data class LearningFilterChanged(
        val filterType: String,
        val value: String,
    ) : AnalyticsEvent(
        name = "learning_filter_changed",
        params = mapOf(
            "filter_type" to filterType,
            "value" to value,
        ),
    )

    data class PackageOpened(
        val packageId: String,
        val source: String = "hub",
    ) : AnalyticsEvent(
        name = "package_opened",
        params = mapOf(
            "package_id" to packageId,
            "source" to source,
        ),
    )

    data class PackageEnrolled(
        val packageId: String,
        val dailyQuota: Int,
    ) : AnalyticsEvent(
        name = "package_enrolled",
        params = mapOf(
            "package_id" to packageId,
            "daily_quota" to dailyQuota,
        ),
    )

    data class PackagePlanSaved(
        val packageId: String,
        val dailyQuota: Int,
    ) : AnalyticsEvent(
        name = "package_plan_saved",
        params = mapOf(
            "package_id" to packageId,
            "daily_quota" to dailyQuota,
        ),
    )

    data class PackagePlanReset(val packageId: String) : AnalyticsEvent(
        name = "package_plan_reset",
        params = mapOf("package_id" to packageId),
    )

    // ------------------------------------------------------------------
    // Core Learning Loop: FSRS Flashcard Review & Word Study
    // ------------------------------------------------------------------

    data class ReviewSessionStarted(
        val mode: String,
        val initialCount: Int,
    ) : AnalyticsEvent(
        name = "review_session_started",
        params = mapOf(
            "mode" to mode,
            "initial_count" to initialCount,
        ),
    )

    data class ReviewAnswerRevealed(val mode: String) : AnalyticsEvent(
        name = "review_answer_revealed",
        params = mapOf("mode" to mode),
    )

    data class ReviewCardRated(
        val rating: String,
        val mode: String,
        val wordId: String,
    ) : AnalyticsEvent(
        name = "review_card_rated",
        params = mapOf(
            "rating" to rating,
            "mode" to mode,
            "word_id" to wordId,
        ),
    )

    data class ReviewSessionCompleted(
        val mode: String,
        val lurnEarned: Int,
    ) : AnalyticsEvent(
        name = "review_session_completed",
        params = mapOf(
            "mode" to mode,
            "lurn_earned" to lurnEarned,
        ),
    )

    data class WordDetailOpened(val wordId: String) : AnalyticsEvent(
        name = "word_detail_opened",
        params = mapOf("word_id" to wordId),
    )

    data class WordBookmarkToggled(
        val wordId: String,
        val bookmarked: Boolean,
    ) : AnalyticsEvent(
        name = "word_bookmark_toggled",
        params = mapOf(
            "word_id" to wordId,
            "bookmarked" to bookmarked,
        ),
    )

    data class WordAudioPlayed(val locale: String) : AnalyticsEvent(
        name = "word_audio_played",
        params = mapOf("locale" to locale),
    )

    // ------------------------------------------------------------------
    // Core Learning Loop: Daily Quiz Funnel
    // ------------------------------------------------------------------

    data class QuizStarted(val questionCount: Int) : AnalyticsEvent(
        name = "quiz_started",
        params = mapOf("question_count" to questionCount),
    )

    data class QuizQuestionAnswered(
        val questionType: String,
        val isCorrect: Boolean,
    ) : AnalyticsEvent(
        name = "quiz_question_answered",
        params = mapOf(
            "question_type" to questionType,
            "is_correct" to isCorrect,
        ),
    )

    data class QuizCompleted(
        val correctCount: Int,
        val totalCount: Int,
        val accuracyPct: Int,
        val durationSec: Long,
        val lurnEarned: Int,
    ) : AnalyticsEvent(
        name = "quiz_completed",
        params = mapOf(
            "correct_count" to correctCount,
            "total_count" to totalCount,
            "accuracy_pct" to accuracyPct,
            "duration_sec" to durationSec,
            "lurn_earned" to lurnEarned,
        ),
    )

    // ------------------------------------------------------------------
    // Profile, Monetization, Notifications & Widgets
    // ------------------------------------------------------------------

    data object ProfileUpdated : AnalyticsEvent(name = "profile_updated")

    data class PromoCodeSubmitted(
        val kind: String,
        val success: Boolean,
    ) : AnalyticsEvent(
        name = "promo_code_submitted",
        params = mapOf(
            "kind" to kind,
            "success" to success,
        ),
    )

    data class PushNotificationsToggled(
        val enabled: Boolean,
        val success: Boolean,
    ) : AnalyticsEvent(
        name = "push_notifications_toggled",
        params = mapOf(
            "enabled" to enabled,
            "success" to success,
        ),
    )

    data class StudyReminderUpdated(
        val hour: Int,
        val minute: Int,
    ) : AnalyticsEvent(
        name = "study_reminder_updated",
        params = mapOf(
            "hour" to hour,
            "minute" to minute,
        ),
    )

    data class CalendarSyncCompleted(val outcome: String) : AnalyticsEvent(
        name = "calendar_sync_completed",
        params = mapOf("outcome" to outcome),
    )

    data class PreferenceChanged(
        val setting: String,
        val value: String,
    ) : AnalyticsEvent(
        name = "preference_changed",
        params = mapOf(
            "setting" to setting,
            "value" to value,
        ),
    )

    data class WidgetPinRequested(
        val style: String,
        val supported: Boolean,
    ) : AnalyticsEvent(
        name = "widget_pin_requested",
        params = mapOf(
            "style" to style,
            "supported" to supported,
        ),
    )
}
