package com.example.proiectcalculmobil.data.remote

import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit API Service for DummyJSON API
 * Documentation: https://dummyjson.com/docs/todos
 */
interface TodoApiService {

    // ==================== AUTH ENDPOINTS ====================

    @POST("auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @GET("auth/me")
    suspend fun getCurrentUser(@Header("Authorization") token: String): Response<UserResponse>

    // ==================== TODO ENDPOINTS ====================

    @GET("todos")
    suspend fun getAllTodos(
        @Query("limit") limit: Int = 30,
        @Query("skip") skip: Int = 0
    ): Response<TodosResponse>

    @GET("todos/{id}")
    suspend fun getTodoById(@Path("id") id: Int): Response<TodoDto>

    @GET("todos/user/{userId}")
    suspend fun getTodosByUser(@Path("userId") userId: Int): Response<TodosResponse>

    @POST("todos/add")
    suspend fun addTodo(@Body todo: TodoRequest): Response<TodoDto>

    @PUT("todos/{id}")
    suspend fun updateTodo(
        @Path("id") id: Int,
        @Body todo: TodoRequest
    ): Response<TodoDto>

    @DELETE("todos/{id}")
    suspend fun deleteTodo(@Path("id") id: Int): Response<TodoDto>

    @GET("todos/random")
    suspend fun getRandomTodo(): Response<TodoDto>
}
