package com.ssafy.lasttable.data.repository

import com.ssafy.lasttable.data.remote.UserService
import com.ssafy.lasttable.data.remote.model.LoginRequest
import com.ssafy.lasttable.data.remote.model.UserRequest

class UserRepository(private val userService: UserService) {
    suspend fun signUp(user: UserRequest) = userService.signUp(user)
    suspend fun getAllUsers() = userService.getAllUsers()
    suspend fun login(user: LoginRequest) = userService.login(user)
}