package com.example.closetai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.closetai.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed class OutfitState {
    object Idle : OutfitState()
    object Loading : OutfitState()
    data class Success(val outfit: List<String>) : OutfitState()
    data class Error(val message: String) : OutfitState()
}

class OutfitViewModel : ViewModel() {

    private val api = ApiClient.api

    private val _state = MutableStateFlow<OutfitState>(OutfitState.Idle)
    val state: StateFlow<OutfitState> = _state.asStateFlow()

    fun generateOutfit(
        categories: List<String>,
        colors: List<String>,
        weather: String
    ) {
        viewModelScope.launch {
            try {
                _state.value = OutfitState.Loading

                val req = OutfitRequest(
                    categories = categories,
                    colors = colors,
                    weather = weather
                )

                val result = api.suggestOutfit(req)

                // Handle different response formats
                val outfitList = when {
                    result.outfit != null -> result.outfit
                    result.error != null -> listOf(result.error)
                    else -> {
                        // Backend returns {top, bottom, shoes} format
                        val items = mutableListOf<String>()
                        try {
                            result.top?.let { top ->
                                val topMap = top as? Map<*, *>
                                val category = topMap?.get("category")?.toString() ?: "Unknown"
                                val color = topMap?.get("color")?.toString() ?: "Unknown"
                                items.add("Top: $category ($color)")
                            }
                            result.bottom?.let { bottom ->
                                val bottomMap = bottom as? Map<*, *>
                                val category = bottomMap?.get("category")?.toString() ?: "Unknown"
                                val color = bottomMap?.get("color")?.toString() ?: "Unknown"
                                items.add("Bottom: $category ($color)")
                            }
                            result.shoes?.let { shoes ->
                                val shoesMap = shoes as? Map<*, *>
                                val category = shoesMap?.get("category")?.toString() ?: "Unknown"
                                val color = shoesMap?.get("color")?.toString() ?: "Unknown"
                                items.add("Shoes: $category ($color)")
                            }
                        } catch (e: Exception) {
                            // Fallback if parsing fails
                            items.add("Outfit generated successfully")
                        }
                        if (items.isEmpty()) {
                            listOf("No outfit found. Add more items to your wardrobe.")
                        } else {
                            items
                        }
                    }
                }

                _state.value = OutfitState.Success(outfitList)

            } catch (e: HttpException) {
                val errorMessage = when (e.code()) {
                    422 -> "Invalid request. Please check your wardrobe items."
                    404 -> "Server endpoint not found. Please check your connection."
                    else -> "Server error: ${e.message()}"
                }
                _state.value = OutfitState.Error(errorMessage)
            } catch (e: IOException) {
                _state.value = OutfitState.Error("Network error. Please check your internet connection.")
            } catch (e: Exception) {
                _state.value = OutfitState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun reset() {
        _state.value = OutfitState.Idle
    }
}
