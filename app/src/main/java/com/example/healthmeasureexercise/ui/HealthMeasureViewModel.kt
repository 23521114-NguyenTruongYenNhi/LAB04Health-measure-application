package com.example.healthmeasureexercise.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthmeasureexercise.data.HealthServicesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.Locale

enum class ScreenMode {
    Workout,
    Unsupported,
    Menu
}

sealed interface WorkoutAction {
    data object Start : WorkoutAction
    data object Pause : WorkoutAction
    data object Resume : WorkoutAction
    data object End : WorkoutAction
    data object OpenMenu : WorkoutAction
    data object CloseMenu : WorkoutAction
    data object RequestPermissions : WorkoutAction
}

data class WorkoutMetric(
    val icon: ImageVector,
    val value: String,
    val tint: Color
)

data class HealthMeasureUiState(
    val screenMode: ScreenMode = ScreenMode.Menu,
    val isExerciseActive: Boolean = false,
    val isPaused: Boolean = false,
    val formattedDuration: String = "00:00",
    val heartRateLabel: String = "-",
    val caloriesLabel: String = "-",
    val distanceLabel: String = "-",
    val floorsLabel: String = "0",
    val statusMessage: String = "Ready to start your workout"
)

class HealthMeasureViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = HealthServicesRepository(application)
    private val _uiState = MutableStateFlow(HealthMeasureUiState())

    val uiState: StateFlow<HealthMeasureUiState> = _uiState.asStateFlow()

    init {
        repository.metrics
            .onEach { metrics ->
                _uiState.value = _uiState.value.copy(
                    screenMode = when {
                        _uiState.value.screenMode == ScreenMode.Menu -> ScreenMode.Menu
                        !metrics.isSupported && !metrics.isExerciseActive && metrics.statusMessage.contains("not available", ignoreCase = true) -> ScreenMode.Unsupported
                        else -> ScreenMode.Workout
                    },
                    isExerciseActive = metrics.isExerciseActive,
                    isPaused = metrics.isPaused,
                    formattedDuration = formatDuration(metrics.elapsedSeconds),
                    heartRateLabel = metrics.heartRate?.toString() ?: "-",
                    caloriesLabel = if (metrics.calories <= 0.0) "-" else "${metrics.calories.toInt()} cal",
                    distanceLabel = if (metrics.distanceMeters <= 0.0) "-" else String.format(Locale.US, "%.2f km", metrics.distanceMeters / 1000.0),
                    floorsLabel = if (metrics.floors <= 0.0) "0" else metrics.floors.toInt().toString(),
                    statusMessage = metrics.statusMessage
                )
            }
            .launchIn(viewModelScope)

        refreshAvailability()
    }

    fun onAction(action: WorkoutAction) {
        when (action) {
            WorkoutAction.Start -> {
                _uiState.value = _uiState.value.copy(screenMode = ScreenMode.Workout)
                repository.startExercise()
            }
            WorkoutAction.Pause -> repository.pauseExercise()
            WorkoutAction.Resume -> repository.resumeExercise()
            WorkoutAction.End -> repository.endExercise()
            WorkoutAction.OpenMenu -> _uiState.value = _uiState.value.copy(screenMode = ScreenMode.Menu)
            WorkoutAction.CloseMenu -> _uiState.value = _uiState.value.copy(screenMode = ScreenMode.Workout)
            WorkoutAction.RequestPermissions -> refreshAvailability()
        }
    }

    fun refreshAvailability() {
        repository.refreshAvailability()
    }

    override fun onCleared() {
        repository.clear()
    }

    private fun formatDuration(seconds: Long): String {
        val minutes = seconds / 60
        val remainSeconds = seconds % 60
        return if (minutes >= 60) {
            val hours = minutes / 60
            val remainMinutes = minutes % 60
            String.format(Locale.US, "%02d:%02d:%02d", hours, remainMinutes, remainSeconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, remainSeconds)
        }
    }
}
