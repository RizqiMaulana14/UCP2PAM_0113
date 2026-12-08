package com.example.ternakku.modeldata

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserData(
    val id: String = "",
    val username: String = "",
    val email: String? = null
)

data class RegisterResponse(
    val message: String = "",
    val data: UserData? = null
)

data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: UserData = UserData()
)

data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)
