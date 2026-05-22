package com.example.studypartner.util

import androidx.compose.material3.SnackbarDuration
import androidx.compose.ui.graphics.Color
import com.example.studypartner.presentation.theme.Green
import com.example.studypartner.presentation.theme.Orange
import com.example.studypartner.presentation.theme.Red
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class Priority(val title: String, val color: Color, val value: Int) {
    LOW(title = "Low", color = Green, value = 0),
    MEDIUM(title = "Medium", color = Orange, value = 1),
    HIGH(title = "High", color = Red, value = 2);

    companion object {
        fun fromInt(value: Int) = entries.firstOrNull { it.value == value } ?: MEDIUM
    }
}

fun Long?.changeMillisToDateString(): String {
    if (this == null) return ""

    val localDate = Instant
        .ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy")

    return localDate.format(formatter)
}

//transform from "seconds" to "hours".and show it in  formated decimal number
fun Long.toHours(): Float{
    // 1 h = 3600 s
    val hours = this.toFloat() / 3600f
    //2 numbers after point
    return "%.2f".format(hours).toFloat()
}

sealed class SnackBarEvent{

    data class ShowSnackBar(
        val message: String,
        val duration: SnackbarDuration = SnackbarDuration.Short
    ): SnackBarEvent()

    data object NavigationUp: SnackBarEvent()
}

fun Int.pad(): String {
    return this.toString().padStart(length = 2, padChar = '0')
}

/*
val date: LocalDate? = this?.let {
        Instant
            .ofEpochMilli(it)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    } ?: LocalDate.now()
    return date.format(DateTimeFormatter.ofPattern("dd MM yyyy"))
 */