package com.example.tasks.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    /** Дата задачи как LocalDate.toEpochDay() */
    val dateEpochDay: Long,
    /** Время задачи в минутах от полуночи */
    val timeMinutes: Int,
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(dateEpochDay)
    val time: LocalTime get() = LocalTime.of(timeMinutes / 60, timeMinutes % 60)
}

fun LocalTime.toMinutes(): Int = hour * 60 + minute

/** DatePicker из Material3 оперирует миллисекундами в UTC. */
fun LocalDate.toPickerMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.fromPickerMillis(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
