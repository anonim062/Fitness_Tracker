package com.example.fitnesstracker

data class User(
    val id: Long = 0,
    val username: String,
    val password: String,
    val name: String,
    val surname: String,
    val email: String
)
