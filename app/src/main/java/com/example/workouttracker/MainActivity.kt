package com.example.workouttracker

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.workouttracker.ui.theme.WorkoutTrackerTheme

class MainActivity : ComponentActivity() {
    private val model by viewModels<WorkoutViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkoutTrackerTheme { Tracker(model) }
        }
    }
}

private enum class Tab(val title: String, val icon: Int) {
    TRAINING("Тренировка", R.drawable.training),
    CATALOG("Каталог", R.drawable.library),
    HISTORY("История", R.drawable.history)
}

@Composable
private fun Tracker(model: WorkoutViewModel) {
    val state by model.diary.collectAsStateWithLifecycle()
    val diary = state ?: return
    var tab by rememberSaveable { mutableStateOf(Tab.TRAINING) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var finishing by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = tab != Tab.TRAINING) { tab = Tab.TRAINING }
    Scaffold(bottomBar = {
        NavigationBar {
            Tab.entries.forEach { item ->
                NavigationBarItem(
                    selected = item == tab,
                    onClick = { tab = item },
                    icon = { Icon(painterResource(item.icon), null) },
                    label = { Text(item.title) }
                )
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Text(tab.title, Modifier.padding(vertical = 16.dp),
                style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            when (tab) {
                Tab.TRAINING -> TrainingScreen(
                    exercises = diary.current,
                    onToggle = model::toggle,
                    onRemove = model::remove,
                    onCatalog = { tab = Tab.CATALOG },
                    onCustom = { selected = -1; adding = true },
                    onFinish = { finishing = true }
                )
                Tab.CATALOG -> CatalogScreen { selected = it; adding = true }
                Tab.HISTORY -> HistoryScreen(diary.history)
            }
        }
    }

    if (adding) {
        ExerciseDialog(catalog.getOrNull(selected), onDismiss = { adding = false }) {
            model.add(it)
            adding = false
            tab = Tab.TRAINING
        }
    }
    if (finishing) {
        AlertDialog(
            onDismissRequest = { finishing = false },
            title = { Text("Завершить тренировку?") },
            text = { Text("В истории сохранятся все упражнения и отметки подходов.") },
            confirmButton = {
                TextButton(onClick = {
                    model.finish()
                    finishing = false
                    tab = Tab.HISTORY
                }) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { finishing = false }) { Text("Назад") } }
        )
    }
}
