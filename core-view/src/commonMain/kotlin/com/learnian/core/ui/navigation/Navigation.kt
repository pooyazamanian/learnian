package com.learnian.core.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith

/**
 * Default push/pop motion shared by every navigation host:
 * the incoming screen slides in from the start edge while the outgoing one
 * drifts back and scales down, giving the stack a physical depth.
 */
fun <T> defaultNavTransitionSpec(): AnimatedContentTransitionScope<T>.() -> ContentTransform = {
    (slideInHorizontally(animationSpec = tween(380, easing = FastOutSlowInEasing)) { width ->
        (width * 0.4f).toInt()
    } +
        fadeIn(animationSpec = tween(300)) +
        scaleIn(initialScale = 0.96f, animationSpec = tween(380, easing = FastOutSlowInEasing)))
        .togetherWith(
            slideOutHorizontally(animationSpec = tween(380, easing = FastOutSlowInEasing)) { width ->
                -(width * 0.25f).toInt()
            } +
                fadeOut(animationSpec = tween(280)) +
                scaleOut(targetScale = 0.95f, animationSpec = tween(380, easing = FastOutSlowInEasing)),
        )
}

/**
 * Root transition matrix for [AppRoute]:
 * - Splash -> anything: cinematic fade & scale reveal.
 * - Entering auth/intro: bottom modal sheet.
 * - Leaving auth: modal exit.
 * - Everything else: parallax push/pop with fade & scale.
 */
val appRouteTransitionSpec: AnimatedContentTransitionScope<AppRoute>.() -> ContentTransform = {
    when {
        initialState is AppRoute.Splash -> {
            (fadeIn(animationSpec = tween(450, delayMillis = 80, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.93f, animationSpec = tween(450, delayMillis = 80, easing = LinearOutSlowInEasing)))
                .togetherWith(
                    fadeOut(animationSpec = tween(350)) +
                        scaleOut(targetScale = 1.05f, animationSpec = tween(350)),
                )
        }

        (targetState is AppRoute.Auth) ||
            (targetState is AppRoute.Intro && initialState !is AppRoute.Intro) -> {
            (slideInVertically(animationSpec = tween(420, easing = FastOutSlowInEasing)) { height ->
                (height * 0.35f).toInt()
            } +
                fadeIn(animationSpec = tween(320)) +
                scaleIn(initialScale = 0.95f, animationSpec = tween(420, easing = FastOutSlowInEasing)))
                .togetherWith(
                    fadeOut(animationSpec = tween(280)) +
                        scaleOut(targetScale = 0.94f, animationSpec = tween(380)),
                )
        }

        initialState is AppRoute.Auth && targetState !is AppRoute.Auth -> {
            (fadeIn(animationSpec = tween(320)) +
                scaleIn(initialScale = 0.94f, animationSpec = tween(350)))
                .togetherWith(
                    slideOutVertically(animationSpec = tween(380, easing = FastOutSlowInEasing)) { height ->
                        (height * 0.35f).toInt()
                    } +
                        fadeOut(animationSpec = tween(280)),
                )
        }

        else -> defaultNavTransitionSpec<AppRoute>().invoke(this)
    }
}