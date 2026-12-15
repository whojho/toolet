package com.example.todolist

import androidx.compose.runtime.Immutable
import java.util.UUID

@Immutable
data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String = ""
)

@Immutable
data class TodoListSheet(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "New list",
    val items: List<TodoItem> = listOf(TodoItem())
)
