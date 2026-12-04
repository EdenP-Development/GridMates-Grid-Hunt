package com.playereden.gridhunt.core

/** Pure visual policy. These inputs contain only player selections and earned cells,
 * never unearned objectives. A null previous snapshot represents initial composition.
 */
object MapFeedbackPolicy {
    fun selectionChanged(previous: GridCell?, current: GridCell?, enabled: Boolean,
        foreground: Boolean): Boolean =
        foreground && enabled && current != null && current != previous

    fun newlyEarned(previous: Set<GridCell>?, current: Set<GridCell>,
        foreground: Boolean): GridCell? {
        if (!foreground || previous == null || !current.containsAll(previous)) return null
        return (current - previous).singleOrNull()
    }
}
