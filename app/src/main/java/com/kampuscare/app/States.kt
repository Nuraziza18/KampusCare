package com.kampuscare.app

import com.kampuscare.app.data.Field
import com.kampuscare.app.data.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class ListState {
    object Empty : ListState()
    data class Success(val notes: List<Note>) : ListState()
}
sealed class FormState {
    object Idle : FormState()
    object Saving : FormState()
    object Success : FormState()
    object NotFound : FormState()
    data class Invalid(val errors: Map<Field, String>) : FormState()
    data class Failed(val message: String) : FormState()
}
sealed class LoadState {
    object NotFound : LoadState()
    data class Found(val note: Note) : LoadState()
}
object Fmt {
    fun time(ms: Long): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(ms))
}
