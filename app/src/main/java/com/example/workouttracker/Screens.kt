package com.example.workouttracker

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CatalogScreen(onSelect: (Int) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itemsIndexed(catalog) { index, item ->
            Card(onClick = { onSelect(index) }) {
                Row(Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(item.picture), null, Modifier.size(72.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                        .padding(6.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(item.name, fontWeight = FontWeight.Bold)
                        Text(item.muscles, style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(painterResource(R.drawable.next), null)
                }
            }
        }
    }
}

private fun Exercise.parameters(): String {
    val unit = if (timed) "сек." else "повт."
    val kg = weight?.toString()?.removeSuffix(".0")?.replace('.', ',')
    return "${sets.size} × $reps $unit" + if (kg == null) "" else "  ·  $kg кг"
}

@Composable
fun TrainingScreen(
    exercises: List<Exercise>,
    onToggle: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit,
    onCatalog: () -> Unit,
    onCustom: () -> Unit,
    onFinish: () -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary)) {
                Column(Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(painterResource(R.drawable.training), null, Modifier.size(36.dp))
                    if (exercises.isEmpty()) {
                        Text("Начните тренировку", style = MaterialTheme.typography.titleLarge)
                        Text("Выберите упражнение из каталога или добавьте своё.")
                    } else {
                        val total = exercises.sumOf { it.sets.size }
                        val done = exercises.sumOf { it.sets.count { marked -> marked } }
                        Text("Выполнено подходов  $done / $total",
                            style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(progress = { done.toFloat() / total },
                            modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primaryContainer,
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f))
                    }
                }
            }
        }
        itemsIndexed(exercises) { index, exercise ->
            Card {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(exercise.name, fontWeight = FontWeight.Bold)
                            Text(exercise.parameters())
                        }
                        IconButton(onClick = { onRemove(index) }) {
                            Icon(painterResource(R.drawable.trash), "Удалить ${exercise.name}")
                        }
                    }
                    Text("Отметьте подходы", Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodySmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(exercise.sets) { number, done ->
                            FilterChip(selected = done, onClick = { onToggle(index, number) },
                                label = { Text(if (done) "✓ ${number + 1}" else "${number + 1}") })
                        }
                    }
                }
            }
        }
        item {
            Button(onClick = onCatalog, modifier = Modifier.fillMaxWidth()) { Text("+  Из каталога") }
            OutlinedButton(onClick = onCustom, modifier = Modifier.fillMaxWidth()) { Text("+  Своё упражнение") }
        }
        if (exercises.isNotEmpty()) {
            item {
                TextButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                    Text("Завершить тренировку")
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(history: List<Workout>) {
    var opened by rememberSaveable { mutableIntStateOf(-1) }
    val format = remember { SimpleDateFormat("d MMMM yyyy, HH:mm", Locale.forLanguageTag("ru")) }
    if (history.isEmpty()) {
        Text("Здесь появятся завершённые тренировки.")
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        itemsIndexed(history) { index, workout ->
            val expanded = opened == index
            Card(onClick = { opened = if (expanded) -1 else index }) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(format.format(Date(workout.date)), fontWeight = FontWeight.Bold)
                    Text("Упражнений: ${workout.exercises.size}   ·   " +
                        if (expanded) "Свернуть" else "Подробнее", color = MaterialTheme.colorScheme.primary)
                    if (expanded) {
                        workout.exercises.forEach { exercise ->
                            HorizontalDivider(Modifier.padding(vertical = 12.dp))
                            Text(exercise.name, fontWeight = FontWeight.Medium)
                            Text(exercise.parameters())
                            Text("Выполнено подходов: ${exercise.sets.count { it }} из ${exercise.sets.size}")
                        }
                    }
                }
            }
        }
    }
}
