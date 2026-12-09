package app.zabanino.kids.ui.features.exercise

/** Keeps every missed exercise in its current session and moves it behind all remaining questions. */
internal object ExerciseQueuePolicy {
    fun <T> moveCurrentToEnd(queue: List<T>, index: Int): List<T> {
        if (index !in queue.indices || index == queue.lastIndex) return queue
        val next = queue.toMutableList()
        val current = next.removeAt(index)
        next.add(current)
        return next
    }
}
