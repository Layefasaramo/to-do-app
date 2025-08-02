// data/model/TodoItem.kt

package com.example.todo.data

import java.util.UUID

// A data class to represent a single to-do item with a unique ID,
// a description, and a completion status.
data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val description: String,
    val isCompleted: Boolean = false
)
