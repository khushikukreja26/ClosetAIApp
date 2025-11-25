package com.example.closetai.network

import okhttp3.MultipartBody
import retrofit2.http.*

interface ClosetApi {

    @GET("/items")
    suspend fun getAllItems(): List<AnalyzeResponse>

    @Multipart
    @POST("/add-item")
    suspend fun addItem(
        @Part image: MultipartBody.Part
    ): AnalyzeResponse

    @POST("/suggest-outfit")
    suspend fun suggestOutfit(
        @Body req: OutfitRequest
    ): OutfitResponse
}