package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.workoutplus.app.R
import com.workoutplus.app.domain.i18n.localName
import com.workoutplus.app.domain.i18n.localSummary
import com.workoutplus.app.domain.model.Workout
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.AppCard
import com.workoutplus.app.ui.components.formatElapsed
import com.workoutplus.app.ui.navigation.Screen
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    appVm: AppViewModel,
    onOpenWorkout: (String, String) -> Unit,
) {
    val plan = appVm.activePlan
    val engine by appVm.engineState.collectAsState()

    var downloading by remember { mutableStateOf(false) }
    var completed by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }

    val suggestedID = appVm.suggestedWorkoutID(plan)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(plan.localName(), maxLines = 1, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(Screen.Plans.route) }) {
                        Icon(Icons.Filled.Layers, contentDescription = stringResource(R.string.plans))
                    }
                },
                actions = {
                    if (downloading) {
                        Text(
                            "$completed/$total",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    } else {
                        IconButton(onClick = {
                            downloading = true
                            completed = 0
                            val urls = appVm.planStore.allImageURLs
                            total = urls.size
                            appVm.prefetchImages(
                                urls,
                                onProgress = { done, _ -> completed = done },
                                onDone = { downloading = false }
                            )
                        }) {
                            Icon(Icons.Filled.ArrowDownward, contentDescription = stringResource(R.string.download_images))
                        }
                    }
                    IconButton(onClick = { navController.navigate(Screen.Run.route) }) {
                        Icon(Icons.Filled.DirectionsRun, contentDescription = stringResource(R.string.run_title))
                    }
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            engine.workout?.let { active ->
                item {
                    InProgressCard(
                        workout = active,
                        restEndsAt = engine.restEndsAt,
                        startDate = engine.startDate,
                        onClick = { onOpenWorkout(engine.planID ?: plan.id, active.id) }
                    )
                }
            }

            item {
                Text(
                    plan.localSummary(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                SectionLabel(stringResource(R.string.next_up))
            }
            plan.workout(suggestedID)?.let { w ->
                item {
                    WorkoutRow(w, highlighted = true) { onOpenWorkout(plan.id, w.id) }
                }
            }

            item {
                SectionLabel(stringResource(R.string.all_workouts))
            }
            items(plan.workouts, key = { it.id }) { w ->
                WorkoutRow(w, highlighted = false) { onOpenWorkout(plan.id, w.id) }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun InProgressCard(workout: Workout, restEndsAt: Long?, startDate: Long?, onClick: () -> Unit) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(restEndsAt, startDate) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val resting = restEndsAt != null && restEndsAt > now

    AppCard(onClick = onClick, accent = Color(0xFFFF9800)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFF9800).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = Color(0xFFFF9800))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(workout.localName(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (resting) Color(0xFF4CAF50) else Color(0xFFFF9800))
                    )
                    Spacer(Modifier.width(6.dp))
                    if (resting) {
                        Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF4CAF50))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            com.workoutplus.app.ui.components.formatClock(((restEndsAt!! - now) / 1000).toInt()),
                            color = Color(0xFF4CAF50),
                            style = MaterialTheme.typography.labelMedium
                        )
                    } else if (startDate != null) {
                        Text(
                            formatElapsed(now - startDate),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.in_progress),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WorkoutRow(workout: Workout, highlighted: Boolean, onClick: () -> Unit) {
    AppCard(
        onClick = onClick,
        accent = if (highlighted) MaterialTheme.colorScheme.primary else null
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (highlighted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    workout.id,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (highlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(workout.localName(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    stringResource(R.string.exercise_count, workout.exercises.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
