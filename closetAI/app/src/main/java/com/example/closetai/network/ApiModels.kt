package com.example.closetai.network

data class AnalyzeResponse(
    val id: String? = null,
    val category: String = "",
    val color: String = "",
    val embedding: List<Float>? = null,
    val image_url: String? = null,
    val error: String? = null
)

data class ClothingItem(
    val id: String,
    val category: String,
    val color: String,
    val imageUrl: String? = null
)

data class OutfitRequest(
    val categories: List<String>,
    val colors: List<String>,
    val weather: String
)

data class OutfitResponse(
    val outfit: List<String>? = null,
    val top: Map<String, Any>? = null,
    val bottom: Map<String, Any>? = null,
    val shoes: Map<String, Any>? = null,
    val error: String? = null
)