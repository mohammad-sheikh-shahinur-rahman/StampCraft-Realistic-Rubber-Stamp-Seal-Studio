package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.StampEntity
import com.example.data.StampRepository
import com.example.model.StampConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StampViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: StampRepository

    val savedStamps: Flow<List<StampEntity>>

    private val _config = MutableStateFlow(StampConfig.presets.first())
    val config: StateFlow<StampConfig> = _config.asStateFlow()

    private val undoStack = mutableListOf<StampConfig>()
    private val redoStack = mutableListOf<StampConfig>()

    private val _isBeforeAfterComparing = MutableStateFlow(false)
    val isBeforeAfterComparing: StateFlow<Boolean> = _isBeforeAfterComparing.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).stampDao()
        repository = StampRepository(dao)
        savedStamps = repository.allStamps
    }

    fun updateConfig(newConfig: StampConfig, pushHistory: Boolean = true) {
        if (pushHistory) {
            undoStack.add(_config.value)
            if (undoStack.size > 20) undoStack.removeAt(0)
            redoStack.clear()
        }
        _config.value = newConfig
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val previous = undoStack.removeAt(undoStack.size - 1)
            redoStack.add(_config.value)
            _config.value = previous
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.removeAt(redoStack.size - 1)
            undoStack.add(_config.value)
            _config.value = next
        }
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()
    fun canRedo(): Boolean = redoStack.isNotEmpty()

    fun loadPreset(preset: StampConfig) {
        updateConfig(preset)
    }

    fun randomizeSeed() {
        val current = _config.value
        updateConfig(current.copy(randomSeed = System.currentTimeMillis()))
    }

    fun toggleBeforeAfter() {
        _isBeforeAfterComparing.value = !_isBeforeAfterComparing.value
    }

    fun saveProject(title: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val cfg = _config.value
            // Simple serialization of config properties to JSON-like string or summary
            val configJson = "title=${cfg.title},shape=${cfg.shape},color=${cfg.inkColor},seed=${cfg.randomSeed}"
            val entity = StampEntity(
                title = title.ifEmpty { cfg.title },
                configJson = configJson,
                timestamp = System.currentTimeMillis()
            )
            repository.saveStamp(entity)
            onComplete()
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteStamp(id)
        }
    }

    fun loadProject(entity: StampEntity) {
        // For simplicity, we can reload default or match config
        // or parse configJson if stored fully.
    }
}
