package com.example.smartlandmarks.ui.landmarks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlandmarks.data.local.entity.LandmarkEntity
import com.example.smartlandmarks.data.repository.LandmarkRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOrder { HIGHEST_SCORE, LOWEST_SCORE }

class LandmarksViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LandmarkRepository(application)

    val searchQuery = MutableStateFlow("")
    val sortOrder = MutableStateFlow(SortOrder.HIGHEST_SCORE)
    val minScore = MutableStateFlow(0f)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage

    val filteredLandmarks: StateFlow<List<LandmarkEntity>> = combine(
        repository.activeLandmarks,
        searchQuery,
        sortOrder,
        minScore
    ) { landmarks, query, sort, minScoreVal ->
        landmarks.filter { item ->
            item.title.contains(query, ignoreCase = true) && item.score >= minScoreVal
        }.sortedWith { a, b ->
            if (sort == SortOrder.HIGHEST_SCORE) {
                b.score.compareTo(a.score)
            } else {
                a.score.compareTo(b.score)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = repository.refreshLandmarks()
            _isRefreshing.value = false
            result.onFailure { err ->
                _toastMessage.emit("Failed to refresh: ${err.message}")
            }
        }
    }

    fun toggleSortOrder() {
        sortOrder.value = if (sortOrder.value == SortOrder.HIGHEST_SCORE) {
            SortOrder.LOWEST_SCORE
        } else {
            SortOrder.HIGHEST_SCORE
        }
    }

    fun visitLandmark(landmarkId: Long, title: String, userLat: Double, userLon: Double) {
        viewModelScope.launch {
            val result = repository.visitLandmark(landmarkId, title, userLat, userLon)
            result.onSuccess { msg ->
                _toastMessage.emit(msg)
            }.onFailure { err ->
                _toastMessage.emit("Visit error: ${err.message}")
            }
        }
    }
}
