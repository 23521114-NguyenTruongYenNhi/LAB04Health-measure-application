package com.example.healthmeasureexercise

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.healthmeasureexercise.ui.HealthMeasureTheme
import com.example.healthmeasureexercise.ui.HealthMeasureUiState
import com.example.healthmeasureexercise.ui.HealthMeasureViewModel
import com.example.healthmeasureexercise.ui.ScreenMode
import com.example.healthmeasureexercise.ui.WorkoutAction
import com.example.healthmeasureexercise.ui.WorkoutMetric

class MainActivity : ComponentActivity() {

    private val viewModel: HealthMeasureViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HealthMeasureTheme {
                val state by viewModel.uiState.collectAsState()
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { viewModel.refreshAvailability() }

                LaunchedEffect(Unit) {
                    permissionLauncher.launch(requiredPermissions())
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0B0C10)
                ) {
                    HealthMeasureRoute(
                        state = state,
                        onAction = { action ->
                            when (action) {
                                WorkoutAction.RequestPermissions -> permissionLauncher.launch(requiredPermissions())
                                else -> viewModel.onAction(action)
                            }
                        }
                    )
                }
            }
        }
    }

    private fun requiredPermissions(): Array<String> {
        val permissions = mutableListOf(
            Manifest.permission.ACTIVITY_RECOGNITION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= 36) {
            permissions += "android.permission.health.READ_HEART_RATE"
            permissions += "android.permission.health.READ_HEALTH_DATA_IN_BACKGROUND"
        } else {
            permissions += Manifest.permission.BODY_SENSORS
            if (Build.VERSION.SDK_INT >= 33) {
                permissions += Manifest.permission.BODY_SENSORS_BACKGROUND
            }
        }
        return permissions.toTypedArray()
    }
}

@Composable
private fun HealthMeasureRoute(
    state: HealthMeasureUiState,
    onAction: (WorkoutAction) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101217)),
        contentAlignment = Alignment.Center
    ) {
        WatchShell {
            when (state.screenMode) {
                ScreenMode.Workout -> WorkoutScreen(state, onAction)
                ScreenMode.Unsupported -> UnsupportedScreen(state, onAction)
                ScreenMode.Menu -> MenuScreen(onAction)
            }
        }
    }
}

@Composable
private fun WatchShell(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .padding(10.dp)
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF252A33), Color(0xFF070809)),
                    radius = 720f
                )
            )
            .border(
                width = 4.dp,
                brush = Brush.sweepGradient(
                    listOf(
                        Color(0xFF5D6674),
                        Color(0xFF1C1F25),
                        Color(0xFF818B98),
                        Color(0xFF1E2229)
                    )
                ),
                shape = CircleShape
            )
            .padding(14.dp),
        content = content
    )
}

@Composable
private fun WorkoutScreen(
    state: HealthMeasureUiState,
    onAction: (WorkoutAction) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Icon(
                imageVector = Icons.Outlined.Menu,
                contentDescription = "Menu",
                tint = Color(0xFF7D8592),
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onAction(WorkoutAction.OpenMenu) }
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        MetricHeadline(icon = Icons.Outlined.Timer, value = state.formattedDuration, accent = Color(0xFFFFA52C))
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            MetricColumn(
                top = WorkoutMetric(Icons.Outlined.FavoriteBorder, state.heartRateLabel, Color(0xFFFFB24A)),
                bottom = WorkoutMetric(Icons.Outlined.Waves, state.distanceLabel, Color(0xFFFFB24A))
            )
            MetricColumn(
                top = WorkoutMetric(Icons.Outlined.LocalFireDepartment, state.caloriesLabel, Color(0xFFFFA52C)),
                bottom = WorkoutMetric(Icons.Outlined.DirectionsRun, state.floorsLabel, Color(0xFFFFB24A))
            )
        }

        if (state.statusMessage.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = state.statusMessage,
                color = Color(0xFF9FA7B7),
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                lineHeight = 11.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        DualActionButtons(
            primaryText = if (state.isExerciseActive) "END" else "START",
            secondaryText = if (state.isPaused) "RESUME" else "PAUSE",
            secondaryEnabled = state.isExerciseActive,
            onPrimary = {
                onAction(if (state.isExerciseActive) WorkoutAction.End else WorkoutAction.Start)
            },
            onSecondary = {
                onAction(if (state.isPaused) WorkoutAction.Resume else WorkoutAction.Pause)
            }
        )
    }
}

@Composable
private fun UnsupportedScreen(
    state: HealthMeasureUiState,
    onAction: (WorkoutAction) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Exercise Sample",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF3A3D42)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "−", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = state.statusMessage.ifBlank { "Exercise not available on this device" },
            color = Color(0xFFD7DBE2),
            fontSize = 11.sp,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        WatchChip(label = "Try permissions again", tint = Color(0xFFFFA52C)) {
            onAction(WorkoutAction.RequestPermissions)
        }
    }
}

@Composable
private fun MenuScreen(onAction: (WorkoutAction) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Recents",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        WatchChip(label = "Exercise Sample\nOngoing Exercise", tint = Color(0xFF41D98E)) {
            onAction(WorkoutAction.Start)
        }
        Spacer(modifier = Modifier.height(10.dp))
        WatchChip(label = "Settings", tint = Color(0xFF69C7FF)) {
            onAction(WorkoutAction.CloseMenu)
        }
        Spacer(modifier = Modifier.height(10.dp))
        WatchChip(label = "Flashlight", tint = Color(0xFFFFC657)) {
            onAction(WorkoutAction.CloseMenu)
        }
    }
}

@Composable
private fun MetricHeadline(icon: ImageVector, value: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MetricColumn(top: WorkoutMetric, bottom: WorkoutMetric) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        MetricItem(top)
        MetricItem(bottom)
    }
}

@Composable
private fun MetricItem(metric: WorkoutMetric) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = metric.icon, contentDescription = null, tint = metric.tint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = metric.value,
            color = Color(0xFFE9EDF3),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DualActionButtons(
    primaryText: String,
    secondaryText: String,
    secondaryEnabled: Boolean,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                .background(Color(0xFFFFA52C))
                .clickable(onClick = onPrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(text = primaryText, color = Color(0xFF2E220B), fontWeight = FontWeight.Black, fontSize = 14.sp)
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp))
                .background(if (secondaryEnabled) Color(0xFFFFA52C) else Color(0xFF38393D))
                .clickable(enabled = secondaryEnabled, onClick = onSecondary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = secondaryText,
                color = if (secondaryEnabled) Color(0xFF2E220B) else Color(0xFF8B8E94),
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun WatchChip(label: String, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF242424))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(tint),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "•", color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = Color(0xFFECEFF4),
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
