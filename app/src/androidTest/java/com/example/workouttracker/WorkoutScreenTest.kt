package com.example.workouttracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class WorkoutScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun completeWorkout() {
        with(compose) {
            waitUntil(10000) { onAllNodesWithText("Каталог").fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText("Каталог").performClick()
            onNodeWithText("Приседания").performClick()
            onNodeWithText("Добавить").performClick()
            onNodeWithText("1").performClick()
            onNodeWithText("✓ 1").assertIsSelected()
            onNodeWithText("Завершить тренировку").performScrollTo().performClick()
            onNodeWithText("Сохранить").performClick()
            onNodeWithText("Подробнее", substring = true).performClick()
            onNodeWithText("Выполнено подходов: 1 из 3").assertIsDisplayed()
        }
    }
}
