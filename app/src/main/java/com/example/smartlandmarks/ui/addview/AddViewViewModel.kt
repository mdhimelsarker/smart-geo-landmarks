package com.example.smartlandmarks.ui.addview

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlandmarks.data.repository.LandmarkRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class AddViewViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LandmarkRepository(application)

    val selectedImageUri = MutableStateFlow<Uri?>(null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _message = MutableSharedFlow<String>()
    val message: SharedFlow<String> = _message

    fun setSelectedImage(uri: Uri?) {
        if (uri != null) {
            val contentResolver = getApplication<Application>().contentResolver
            val inputStream = contentResolver.openInputStream(uri)
            val size = inputStream?.available() ?: 0
            inputStream?.close()

            // 2MB limit = 2 * 1024 * 1024 = 2,097,152 bytes
            if (size > 2 * 1024 * 1024) {
                viewModelScope.launch {
                    _message.emit("Image size exceeds 2MB limit! Please select a smaller image.")
                }
                return
            }
        }
        selectedImageUri.value = uri
    }

    fun submitLandmark(title: String, latStr: String, lonStr: String) {
        if (title.isBlank()) {
            viewModelScope.launch { _message.emit("Please enter a valid title.") }
            return
        }
        val lat = latStr.toDoubleOrNull()
        if (lat == null || lat < -90 || lat > 90) {
            viewModelScope.launch { _message.emit("Please enter a valid latitude (-90 to 90).") }
            return
        }
        val lon = lonStr.toDoubleOrNull()
        if (lon == null || lon < -180 || lon > 180) {
            viewModelScope.launch { _message.emit("Please enter a valid longitude (-180 to 180).") }
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            var imagePart: MultipartBody.Part? = null

            val uri = selectedImageUri.value
            if (uri != null) {
                val contentResolver = getApplication<Application>().contentResolver
                val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
                val inputStream = contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes != null) {
                    val requestFile = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                    imagePart = MultipartBody.Part.createFormData("image", "landmark_upload.jpg", requestFile)
                }
            }

            val result = repository.createLandmark(title.trim(), lat, lon, imagePart)
            _isLoading.value = false
            result.onSuccess { msg ->
                selectedImageUri.value = null
                _message.emit(msg)
            }.onFailure { err ->
                _message.emit("Create failed: ${err.message}")
            }
        }
    }

    fun deleteLandmark(idStr: String) {
        val id = idStr.toLongOrNull()
        if (id == null) {
            viewModelScope.launch { _message.emit("Please enter a valid numerical Landmark ID.") }
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.deleteLandmark(id)
            _isLoading.value = false
            result.onSuccess { msg ->
                _message.emit(msg)
            }.onFailure { err ->
                _message.emit("Delete failed: ${err.message}")
            }
        }
    }

    fun restoreLandmark(idStr: String) {
        val id = idStr.toLongOrNull()
        if (id == null) {
            viewModelScope.launch { _message.emit("Please enter a valid numerical Landmark ID.") }
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.restoreLandmark(id)
            _isLoading.value = false
            result.onSuccess { msg ->
                _message.emit(msg)
            }.onFailure { err ->
                _message.emit("Restore failed: ${err.message}")
            }
        }
    }
}
