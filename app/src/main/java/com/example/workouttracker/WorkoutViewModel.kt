package com.example.workouttracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = DiaryStorage(application)
    private val _diary = MutableStateFlow<Diary?>(null)
    val diary = _diary.asStateFlow()

    init {
        viewModelScope.launch {
            _diary.value = withContext(Dispatchers.IO) { storage.load() }
        }
    }

    // Быстрые нажатия не должны менять порядок записи в хранилище.
    private val saveLock = Mutex()

    private fun update(change: (Diary) -> Diary) {
        viewModelScope.launch {
            val current = _diary.value ?: return@launch
            val updated = change(current)
            _diary.value = updated
            saveLock.withLock {
                withContext(Dispatchers.IO) { storage.save(updated) }
            }
        }
    }

    fun add(exercise: Exercise) = update {
        it.copy(current = it.current + exercise)
    }

    fun remove(index: Int) = update {
        it.copy(current = it.current.filterIndexed { i, _ -> i != index })
    }

    fun toggle(index: Int, set: Int) = update {
        val exercises = it.current.toMutableList()
        exercises[index] = exercises[index].toggle(set)
        it.copy(current = exercises)
    }

    fun finish() = update { it.finish(System.currentTimeMillis()) }
}
