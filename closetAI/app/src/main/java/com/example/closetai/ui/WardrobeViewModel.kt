package com.example.closetai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.closetai.network.ApiClient
import com.example.closetai.network.ClothingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed class WardrobeState {
    object Idle : WardrobeState()
    object Loading : WardrobeState()
    data class Success(val items: List<ClothingItem>) : WardrobeState()
    data class Error(val message: String) : WardrobeState()
}

class WardrobeViewModel : ViewModel() {

    private val api = ApiClient.api

    private val _state = MutableStateFlow<WardrobeState>(WardrobeState.Idle)
    val state: StateFlow<WardrobeState> = _state.asStateFlow()

    private val _clothes = MutableStateFlow<List<ClothingItem>>(emptyList())
    val clothes: StateFlow<List<ClothingItem>> = _clothes.asStateFlow()

    init {
        loadWardrobe()
    }

    fun loadWardrobe() {
        viewModelScope.launch {
            try {
                _state.value = WardrobeState.Loading

                val response = api.getAllItems()
                val items = response
                    .filter { it.id != null && it.category.isNotEmpty() && it.color.isNotEmpty() }
                    .map { item ->
                        ClothingItem(
                            id = item.id ?: "",
                            category = item.category,
                            color = item.color,
                            imageUrl = item.image_url
                        )
                    }

                _clothes.value = items
                _state.value = WardrobeState.Success(items)

            } catch (e: HttpException) {
                val errorMessage = when (e.code()) {
                    404 -> "Wardrobe not found. Please check your connection."
                    else -> "Server error: ${e.message()}"
                }
                _state.value = WardrobeState.Error(errorMessage)
            } catch (e: IOException) {
                _state.value = WardrobeState.Error("Network error. Please check your internet connection.")
            } catch (e: Exception) {
                _state.value = WardrobeState.Error(e.message ?: "Failed to load wardrobe")
            }
        }
    }

    fun refresh() {
        loadWardrobe()
    }
}
