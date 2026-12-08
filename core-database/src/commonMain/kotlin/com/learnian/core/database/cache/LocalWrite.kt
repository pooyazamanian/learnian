package com.learnian.core.database.cache

/**
 * Runs [commit] only when [next] differs from what is already stored.
 *
 * Every remote answer is written through a local source, and those answers
 * repeat on each screen load. Comparing first keeps an unchanged payload out
 * of SQLite: no `UPDATE` runs, no SQLDelight observer re-emits, and a screen
 * that already shows the data is not redrawn with the same values.
 *
 * @return `true` when the row was actually written.
 */
inline fun <T> writeIfChanged(current: T?, next: T, commit: () -> Unit): Boolean {
    if (current == next) return false
    commit()
    return true
}