
package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import com.example.todo.data.TodoItem
import com.example.myapplication.data.repository.TokenRepository // Corrected: Import the TokenRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class TodoListViewModel @Inject constructor(
    // Corrected: Inject the TokenRepository
    private val tokenRepository: TokenRepository
) : ViewModel() {

    // A private MutableStateFlow to store the list of to-do items.
    private val _todoItems = MutableStateFlow<List<TodoItem>>(emptyList())
    // A public StateFlow to expose the list to the UI in a read-only manner.
    val todoItems: StateFlow<List<TodoItem>> = _todoItems.asStateFlow()

    // Corrected: StateFlow to hold the user's name for display.
    private val _userName = MutableStateFlow<String>("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    init {
        // Corrected: Fetch the user's name from the repository on ViewModel initialization.
        _userName.value = tokenRepository.getUserName()
    }

    /**
     * Adds a new to-do item to the list.
     * @param description The text of the new task.
     */
    fun addTodoItem(description: String) {
        if (description.isNotBlank()) {
            val newTodo = TodoItem(description = description.trim())
            _todoItems.value = _todoItems.value + newTodo
        }
    }

    /**
     * Removes a specific to-do item from the list.
     * @param item The item to be removed.
     */
    fun removeTodoItem(item: TodoItem) {
        _todoItems.value = _todoItems.value - item
    }

    /**
     * Toggles the completion status of a to-do item.
     * @param item The item to be updated.
     */
    fun toggleTodoCompletion(item: TodoItem) {
        _todoItems.value = _todoItems.value.map {
            if (it.id == item.id) {
                it.copy(isCompleted = !it.isCompleted)
            } else {
                it
            }
        }
    }

    /**
     * Edits the description of a to-do item.
     * @param itemId The unique ID of the item to edit.
     * @param newDescription The new description for the task.
     */
    fun editTodoItem(itemId: String, newDescription: String) {
        _todoItems.value = _todoItems.value.map {
            if (it.id == itemId) {
                it.copy(description = newDescription)
            } else {
                it
            }
        }
    }
}
