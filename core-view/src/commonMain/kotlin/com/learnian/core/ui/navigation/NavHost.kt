package com.learnian.core.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Animated host that renders the destination currently exposed by a [NavController].
 *
 * The host owns no state: pass `controller.currentRoute` so every stack change
 * (push, pop, replace, reset) re-renders the matching destination with the
 * matching [transitionSpec].
 */
@Composable
fun <T> AnimatedNavHost(
    currentRoute: T,
    modifier: Modifier = Modifier,
    transitionSpec: (AnimatedContentTransitionScope<T>.() -> ContentTransform)? = null,
    content: @Composable (T) -> Unit,
) {
    val resolvedSpec: AnimatedContentTransitionScope<T>.() -> ContentTransform =
        transitionSpec ?: defaultNavTransitionSpec()

    AnimatedContent(
        targetState = currentRoute,
        modifier = modifier,
        transitionSpec = resolvedSpec,
        label = "NavTransition",
    ) { targetRoute ->
        content(targetRoute)
    }
}