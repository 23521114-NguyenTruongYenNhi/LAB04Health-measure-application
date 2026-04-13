package com.example.healthmeasureexercise.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WorkoutMetrics(
    val isSupported: Boolean = true,
    val isExerciseActive: Boolean = false,
    val isPaused: Boolean = false,
    val heartRate: Int? = 98,
    val calories: Double = 1.8,
    val distanceMeters: Double = 180.0,
    val floors: Double = 1.0,
    val elapsedSeconds: Long = 45L,
    val statusMessage: String = "Sample data loaded. Tap START to simulate workout."
)

class HealthServicesRepository(
    context: Context
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _metrics = MutableStateFlow(WorkoutMetrics())
    private var tickerJob: Job? = null

    val metrics: StateFlow<WorkoutMetrics> = _metrics.asStateFlow()

    fun refreshAvailability() {
        _metrics.value = _metrics.value.copy(
            isSupported = false,
            heartRate = 98,
            calories = 1.8,
            distanceMeters = 180.0,
            floors = 1.0,
            elapsedSeconds = 45L,
            statusMessage = "Demo mode ready. Sample workout data is available."
        )
    }

    fun startExercise() {
        tickerJob?.cancel()
        _metrics.value = _metrics.value.copy(
            isExerciseActive = true,
            isPaused = false,
            elapsedSeconds = _metrics.value.elapsedSeconds,
            heartRate = 126,
            calories = _metrics.value.calories,
            distanceMeters = _metrics.value.distanceMeters,
            floors = _metrics.value.floors,
            statusMessage = if (_metrics.value.isSupported) {
                "Workout in progress"
            } else {
                "Demo workout running"
            }
        )

        tickerJob = repositoryScope.launch {
            while (true) {
                delay(1_000)
                val current = _metrics.value
                if (!current.isExerciseActive || current.isPaused) continue

                _metrics.value = current.copy(
                    elapsedSeconds = current.elapsedSeconds + 1,
                    heartRate = nextHeartRate(current.elapsedSeconds),
                    calories = current.calories + 0.08,
                    distanceMeters = current.distanceMeters + 2.6,
                    floors = current.floors + 0.004
                )
            }
        }
    }

    fun pauseExercise() {
        _metrics.value = _metrics.value.copy(
            isPaused = true,
            statusMessage = "Workout paused"
        )
    }

    fun resumeExercise() {
        _metrics.value = _metrics.value.copy(
            isPaused = false,
            statusMessage = "Workout resumed"
        )
    }

    fun endExercise() {
        tickerJob?.cancel()
        _metrics.value = WorkoutMetrics(
            isSupported = _metrics.value.isSupported,
            heartRate = 102,
            calories = _metrics.value.calories,
            distanceMeters = _metrics.value.distanceMeters,
            floors = _metrics.value.floors,
            elapsedSeconds = _metrics.value.elapsedSeconds,
            statusMessage = "Workout ended. Sample summary kept on screen."
        )
    }

    fun clear() {
        tickerJob?.cancel()
        repositoryScope.cancel()
    }

    private fun nextHeartRate(elapsedSeconds: Long): Int {
        val pattern = listOf(126, 128, 129, 131, 133, 132, 134, 136)
        return pattern[(elapsedSeconds % pattern.size).toInt()]
    }
}
