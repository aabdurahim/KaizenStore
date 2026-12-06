package com.example.kaizenstore.network

import com.example.kaizenstore.network.dto.RequestDto
import retrofit2.http.*

interface RequestsApi {

    // Получение всех заявок
    @GET("requests")
    suspend fun getRequests(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<RequestDto>

    // Создание новой заявки
    @POST("requests")
    suspend fun createRequest(
        @Body request: RequestDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): List<RequestDto>

    // Изменение статуса заявки
    @PATCH("requests")
    suspend fun updateStatus(
        @Query("id") id: String,
        @Body body: Map<String, String>,
        @Header("Prefer") prefer: String = "return=representation"
    ): List<RequestDto>

    // Сохранение оценки и комментария
    @PATCH("requests")
    suspend fun submitFeedback(
        @Query("id") id: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>,
        @Header("Prefer") prefer: String = "return=representation"
    ): List<RequestDto>
}