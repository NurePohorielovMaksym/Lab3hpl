package com.example.lab3_hpl.model

enum class Role { ADMIN, USER }

data class User(
    val id: String,
    val email: String,
    val name: String,
    val role: Role
)
