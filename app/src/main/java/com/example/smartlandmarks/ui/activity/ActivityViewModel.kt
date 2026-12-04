package com.example.smartlandmarks.ui.activity

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlandmarks.data.local.entity.VisitEntity
import com.example.smartlandmarks.data.repository.LandmarkRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ActivityViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LandmarkRepository(application)

    val visitHistory: StateFlow<List<VisitEntity>> = repository.visitHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}
