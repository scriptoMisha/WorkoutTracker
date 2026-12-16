package com.example.workouttracker

import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Test

class WorkoutTest {
    private val exercise = createExercise(" Приседания ", "3", "12", "")!!

    @Test fun optionalWeight() {
        assertEquals("Приседания", exercise.name)
        assertNull(exercise.weight)
        assertEquals(12.5, createExercise("Жим", "1", "5", "12,5")!!.weight!!, 0.001)
    }

    @Test fun invalidInput() {
        assertNull(createExercise(" ", "3", "10", ""))
        assertNull(createExercise("Жим", "0", "10", ""))
        assertNull(createExercise("Жим", "99999999999", "10", ""))
        assertNull(createExercise("Жим", "2", "-2", ""))
        for (weight in listOf("-1", "NaN", "1,2.3", "0", "abc")) {
            assertNull(createExercise("Жим", "3", "10", weight))
        }
    }

    @Test fun toggleOnlyOneSet() {
        val changed = exercise.toggle(1)
        assertEquals(listOf(false, true, false), changed.sets)
        assertEquals(exercise, changed.toggle(1))
    }

    @Test fun saveAndRestore() {
        val first = Diary(listOf(exercise.toggle(0))).finish(100)
        assertTrue(first.current.isEmpty())
        assertEquals(first, first.finish(150))
        val second = first.copy(current = listOf(exercise)).finish(200)
        assertEquals(listOf(200L, 100L), second.history.map { it.date })
        val diary = second.copy(current = listOf(exercise))
        val gson = Gson()
        assertEquals(diary, gson.fromJson(gson.toJson(diary), Diary::class.java))
    }
}
