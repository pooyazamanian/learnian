package com.learnian.app.analytics

/**
 * Minimal cross-platform bridge so Compose Multiplatform routes can report
 * real screen names to platform Firebase Analytics without pulling Firebase
 * dependencies into the shared module.
 */
object ScreenTracker {
    private var logger: ((screenName: String, screenClass: String) -> Unit)? = null

    fun register(handler: (screenName: String, screenClass: String) -> Unit) {
        logger = handler
    }

    fun logScreen(screenName: String, screenClass: String = screenName) {
        logger?.invoke(screenName, screenClass)
    }
}
