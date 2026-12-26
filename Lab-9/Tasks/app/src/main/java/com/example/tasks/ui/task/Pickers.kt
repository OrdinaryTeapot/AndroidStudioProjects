package com.example.tasks.ui.task

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.tasks.R
import com.example.tasks.data.fromPickerMillis
import com.example.tasks.data.toPickerMillis
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialDate.toPickerMillis())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onDateSelected(it.fromPickerMillis()) } },
                enabled = state.selectedDateMillis != null,
            ) { Text(R.string.ok) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(R.string.cancel) } },
    ) { DatePicker(state = state) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksTimePickerDialog(
    initialTime: LocalTime,
    onDismiss: () -> Unit,
    onTimeSelected: (LocalTime) -> Unit,
) {
    val state = rememberTimePickerState(initialTime.hour, initialTime.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onTimeSelected(LocalTime.of(state.hour, state.minute)) }) { Text(R.string.ok) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(R.string.cancel) } },
        text = { TimePicker(state = state) },
    )
}

@Composable
private fun Text(resId: Int) = androidx.compose.material3.Text(stringResource(resId))
