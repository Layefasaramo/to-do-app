// repository/AuthRepository.kt
package com.example.todo.repository

import com.example.todo.data.api.AuthApi
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val api: AuthApi
) {

}
