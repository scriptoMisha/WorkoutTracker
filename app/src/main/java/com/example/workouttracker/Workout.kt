package com.example.workouttracker

data class Exercise(
    val name: String,
    val reps: Int,
    val weight: Double?,
    val sets: List<Boolean>,
    val timed: Boolean = false
) {
    fun toggle(index: Int): Exercise {
        val updated = sets.toMutableList()
        updated[index] = !updated[index]
        return copy(sets = updated)
    }
}

data class Workout(val date: Long, val exercises: List<Exercise>)

data class Diary(
    val current: List<Exercise> = emptyList(),
    val history: List<Workout> = emptyList()
) {
    fun finish(date: Long): Diary {
        if (current.isEmpty()) return this
        return Diary(history = listOf(Workout(date, current)) + history)
    }
}

fun createExercise(
    name: String, sets: String, reps: String, weight: String, timed: Boolean = false
): Exercise? {
    val count = sets.toIntOrNull() ?: return null
    val repetitions = reps.toIntOrNull() ?: return null
    if (name.isBlank() || count !in 1..30 || repetitions !in 1..999) return null

    val kg = weight.trim().replace(',', '.')
    if (kg.isNotEmpty() && !kg.matches(Regex("[0-9]{1,3}([.][0-9]{1,2})?"))) return null
    val value = kg.toDoubleOrNull()
    if (value != null && value <= 0) return null
    return Exercise(name.trim(), repetitions, value, List(count) { false }, timed)
}
