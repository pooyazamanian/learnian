package com.learnian.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Type-safe, state-driven navigation controller for Compose Multiplatform.
 *
 * The stack is the single source of truth: [currentRoute] always mirrors the top of
 * [stack], so recomposition, state restoration and platform back all read the same
 * value. Prefer the typed [AppNavigator] in app code and use this class directly
 * only when a raw controller is required.
 *
 * @param T route type of the hosting graph.
 */
@Stable
class NavController<T>(initialRoute: T) {

    private val backStack = mutableStateListOf(initialRoute)

    /** Route currently rendered by the host. Always equals the top of [stack]. */
    var currentRoute by mutableStateOf(initialRoute)
        private set

    /** Immutable snapshot of the whole stack, bottom (root) to top (current). */
    val stack: List<T> get() = backStack.toList()

    /** `true` when a previous destination exists and [pop] can succeed. */
    val canPop: Boolean get() = backStack.size > 1

    /** Number of destinations currently on the stack (at least 1). */
    val depth: Int get() = backStack.size

    /**
     * Pushes [destination] on top of the stack.
     * Navigating to the route already on top is a no-op, so double taps never
     * stack the same screen twice.
     */
    fun navigate(destination: T) {
        if (destination == currentRoute) return
        backStack.add(destination)
        currentRoute = destination
    }

    /** Pops the top destination. Returns `false` when the root is showing. */
    fun pop(): Boolean {
        if (!canPop) return false
        backStack.removeAt(backStack.lastIndex)
        currentRoute = backStack.last()
        return true
    }

    /**
     * Pops every destination above the last one matching [predicate].
     * Returns `false` (and leaves the stack untouched) when nothing matches.
     */
    fun popTo(predicate: (T) -> Boolean): Boolean {
        val index = backStack.indexOfLast(predicate)
        if (index < 0) return false
        while (backStack.size > index + 1) {
            backStack.removeAt(backStack.lastIndex)
        }
        currentRoute = backStack.last()
        return true
    }

    /** Replaces the top destination without growing the stack (no back target left). */
    fun replace(destination: T) {
        if (backStack.isEmpty()) {
            backStack.add(destination)
        } else {
            backStack[backStack.lastIndex] = destination
        }
        currentRoute = destination
    }

    /** Clears the whole stack and starts a new root (used by the auth funnel). */
    fun resetTo(destination: T) {
        backStack.clear()
        backStack.add(destination)
        currentRoute = destination
    }
}

/** Creates and remembers a [NavController] bound to the composition lifecycle. */
@Composable
fun <T> rememberNavController(initialRoute: T): NavController<T> =
    remember { NavController(initialRoute) }