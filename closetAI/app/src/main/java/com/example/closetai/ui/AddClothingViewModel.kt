package com.example.closetai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.closetai.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException

sealed class AddState {
    object Idle : AddState()
    object Loading : AddState()
    data class Success(val item: ClothingItem) : AddState()
    data class Error(val message: String) : AddState()
}

class AddClothingViewModel : ViewModel() {

    private val api = ApiClient.api

    private val _state = MutableStateFlow<AddState>(AddState.Idle)
    val state: StateFlow<AddState> = _state.asStateFlow()

    fun analyzeClothing(imageFile: File, mimeType: String = "image/jpeg") {
        viewModelScope.launch {
            try {
                _state.value = AddState.Loading

                // Validate file exists and is readable
                if (!imageFile.exists() || !imageFile.canRead()) {
                    _state.value = AddState.Error("Cannot read image file. Please try again.")
                    return@launch
                }

                if (imageFile.length() == 0L) {
                    _state.value = AddState.Error("Image file is empty. Please select a valid image.")
                    return@launch
                }

                // Use specific MIME type instead of generic "image/*"
                val mediaType = mimeType.toMediaType()
                val reqBody = imageFile.asRequestBody(mediaType)

                // Ensure filename has proper extension
                val filename = if (imageFile.name.contains(".")) {
                    imageFile.name
                } else {
                    val ext = when {
                        mimeType.contains("png") -> "png"
                        mimeType.contains("webp") -> "webp"
                        else -> "jpg"
                    }
                    "${imageFile.name}.$ext"
                }

                val multipart = MultipartBody.Part.createFormData(
                    name = "image",
                    filename = filename,
                    body = reqBody
                )

                val result = api.addItem(multipart)

                // Check if backend returned an error
                if (result.error != null) {
                    _state.value = AddState.Error(result.error)
                    return@launch
                }

                if (result.id == null || result.category.isEmpty() || result.color.isEmpty()) {
                    _state.value = AddState.Error("Failed to analyze image. Please try another image.")
                    return@launch
                }

                val clothing = ClothingItem(
                    id = result.id ?: "",
                    category = result.category,
                    color = result.color
                )

                _state.value = AddState.Success(clothing)

            } catch (e: HttpException) {
                // Try to parse error response
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = when (e.code()) {
                    422 -> {
                        if (errorBody?.contains("error") == true) {
                            // Backend returned {"error": "..."}
                            errorBody
                        } else {
                            "Invalid image format. Please try another image."
                        }
                    }
                    404 -> "Server endpoint not found. Please check your connection."
                    400 -> "Bad request. ${errorBody ?: e.message()}"
                    else -> "Server error (${e.code()}): ${errorBody ?: e.message()}"
                }
                _state.value = AddState.Error(errorMessage)
            } catch (e: IOException) {
                _state.value = AddState.Error("Network error. Please check your internet connection.")
            } catch (e: Exception) {
                _state.value = AddState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    fun reset() {
        _state.value = AddState.Idle
    }
}
