package com.example.smartlandmarks.ui.map

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlandmarks.data.local.entity.LandmarkEntity
import com.example.smartlandmarks.data.repository.LandmarkRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LandmarkRepository(application)

    val activeLandmarks: StateFlow<List<LandmarkEntity>> = repository.activeLandmarks.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage

    fun refreshLandmarks() {
        viewModelScope.launch {
            repository.refreshLandmarks()
        }
    }

    fun visitLandmark(landmarkId: Long, title: String, userLat: Double, userLon: Double) {
        viewModelScope.launch {
            val result = repository.visitLandmark(landmarkId, title, userLat, userLon)
            result.onSuccess { msg ->
                _toastMessage.emit(msg)
            }.onFailure { err ->
                _toastMessage.emit("Visit failed: ${err.message}")
            }
        }
    }

    fun getScoreColorHex(score: Double, landmarks: List<LandmarkEntity>): String {
        if (landmarks.isEmpty()) return "#16A34A" // Default Green
        val minScore = landmarks.minOf { it.score }
        val maxScore = landmarks.maxOf { it.score }
        if (maxScore == minScore) return "#16A34A"

        val range = maxScore - minScore
        val lowThreshold = minScore + (range / 3.0)
        val highThreshold = minScore + (range * 2.0 / 3.0)

        return when {
            score >= highThreshold -> "#16A34A" // Green
            score >= lowThreshold -> "#EA580C"  // Orange
            else -> "#DC2626"                   // Red
        }
    }
}
