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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun ExerciseDialog(item: CatalogItem?, onDismiss: () -> Unit, onAdd: (Exercise) -> Unit) {
    val timed = item?.timed == true
    var name by rememberSaveable { mutableStateOf(item?.name.orEmpty()) }
    var sets by rememberSaveable { mutableStateOf("3") }
    var reps by rememberSaveable { mutableStateOf(if (timed) "30" else "10") }
    var weight by rememberSaveable { mutableStateOf("") }
    val exercise = createExercise(name, sets, reps, weight, timed)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item?.name ?: "Своё упражнение") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (item != null) {
                    Image(painterResource(item.picture), item.name,
                        Modifier.fillMaxWidth().height(126.dp))
                    Text(item.technique)
                } else {
                    OutlinedTextField(name, { name = it.take(60) },
                        label = { Text("Название") }, singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(sets, { sets = it }, Modifier.weight(1f),
                        label = { Text("Подходы") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(reps, { reps = it }, Modifier.weight(1f),
                        label = { Text(if (timed) "Секунды" else "Повторы") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                OutlinedTextField(weight, { weight = it }, Modifier.fillMaxWidth(),
                    label = { Text("Вес, кг (необязательно)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                if (exercise == null) {
                    val error = when {
                        name.isBlank() -> "Введите название"
                        sets.toIntOrNull() !in 1..30 -> "Количество подходов от 1 до 30"
                        reps.toIntOrNull() !in 1..999 -> "Введите целое число от 1 до 999"
                        else -> "Укажите вес от 0,01 до 999,99 кг или оставьте поле пустым"
                    }
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(enabled = exercise != null, onClick = { exercise?.let(onAdd) }) { Text("Добавить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
