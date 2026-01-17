package com.example.proiectcalculmobil.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Objects for the DummyJSON API
 * API: https://dummyjson.com/todos
 */

// Response wrapper for list of todos
data class TodosResponse(
    @SerializedName("todos") val todos: List<TodoDto>,
    @SerializedName("total") val total: Int,
    @SerializedName("skip") val skip: Int,
    @SerializedName("limit") val limit: Int
)

// Single Todo item from API
data class TodoDto(
    @SerializedName("id") val id: Int,
    @SerializedName("todo") val todo: String,
    @SerializedName("completed") val completed: Boolean,
    @SerializedName("userId") val userId: Int
)

// Request body for creating/updating a todo
data class TodoRequest(
    @SerializedName("todo") val todo: String,
    @SerializedName("completed") val completed: Boolean,
    @SerializedName("userId") val userId: Int
)

// Auth related DTOs
data class LoginRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class LoginResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("image") val image: String,
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)

data class UserResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String
)
