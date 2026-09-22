package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.workoutplus.app.R
import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.formatClock
import com.workoutplus.app.ui.components.AppCard
import com.workoutplus.app.ui.components.formatElapsed
import com.workoutplus.app.ui.navigation.Screen
import com.workoutplus.app.domain.i18n.localName
import com.workoutplus.app.domain.i18n.localFocus
import com.workoutplus.app.domain.i18n.localCategory
import com.workoutplus.app.domain.i18n.localPrescription
import com.workoutplus.app.domain.i18n.localRestText
import com.workoutplus.app.ui.theme.categoryColor
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    navController: NavHostController,
    appVm: AppViewModel,
    planID: String,
    workoutID: String,
) {
    val context = LocalContext.current
    val plans by appVm.plans.collectAsState()
    val engine by appVm.engineState.collectAsState()
    val bodyStats by appVm.bodyStats.collectAsState()

    val plan = plans.firstOrNull { it.id == planID }
    val workout = plan?.workout(workoutID)

    if (workout == null || plan == null) {
        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.exercises))
        }
        return
    }

    val isLive = appVm.engine.isRunning(workout, planID)
    var showFinish by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }
    var quickMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(workout.localName()) }) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Text(workout.localFocus(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item {
                    Text(stringResource(R.string.exercises), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(workout.exercises, key = { it.id }) { exercise ->
                    val effective = appVm.engine.effective(exercise)
                    ExerciseRow(
                        exercise = effective,
                        isSubstituted = effective.id != exercise.id,
                        done = if (isLive) appVm.engine.completedSets(exercise.id) else 0,
                        planned = maxOf(effective.sets, 1),
                        logged = isLive && appVm.engine.isLogged(exercise.id),
                        supersetLabel = exercise.supersetGroup,
                        showQuickLog = isLive,
                        onQuickLog = {
                            appVm.quickLog(context, exercise)
                            quickMessage = context.getString(
                                R.string.quick_logged,
                                effective.localName(),
                                context.getString(if (appVm.engine.isLogged(exercise.id)) R.string.as_suggested else R.string.with_empty_sheet)
                            )
                        },
                        onClick = {
                            navController.navigate(Screen.ExerciseDetail.create(planID, workoutID, exercise.id))
                        }
                    )
                }
                quickMessage?.let { msg ->
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = Color(0xFF4CAF50))
                        }
                    }
                }
                engine.lastSaveError?.let { err ->
                    item { Text(err, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF9800)) }
                }
            }

            if (isLive && engine.restEndsAt != null) {
                RestBar(appVm)
            }
            BottomBar(
                isLive = isLive,
                anotherActive = engine.isActive && !isLive,
                startDate = engine.startDate,
                onStart = { appVm.startWorkout(workout, planID) },
                onDiscard = { showDiscard = true },
                onFinish = { showFinish = true },
            )
        }
    }

    if (showFinish) {
        AlertDialog(
            onDismissRequest = { showFinish = false },
            title = { Text(stringResource(R.string.finish_this_workout)) },
            confirmButton = {
                TextButton(onClick = {
                    showFinish = false
                    appVm.finishWorkout { }
                }) { Text(stringResource(R.string.finish_and_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showFinish = false }) { Text(stringResource(R.string.keep_going)) }
            }
        )
    }
    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text(stringResource(R.string.discard_this_workout)) },
            confirmButton = {
                TextButton(onClick = {
                    showDiscard = false
                    appVm.cancelWorkout()
                }) { Text(stringResource(R.string.discard), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDiscard = false }) { Text(stringResource(R.string.keep_going)) }
            }
        )
    }
}

@Composable
private fun ExerciseRow(
    exercise: ExerciseTemplate,
    isSubstituted: Boolean,
    done: Int,
    planned: Int,
    logged: Boolean,
    supersetLabel: String?,
    showQuickLog: Boolean,
    onQuickLog: () -> Unit,
    onClick: () -> Unit,
) {
    AppCard(
        onClick = onClick,
        accent = categoryColor(exercise.category),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 14.dp, end = 10.dp, top = 13.dp, bottom = 13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(exercise.localName(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (isSubstituted) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.SwapHoriz, contentDescription = stringResource(R.string.substituted_label), modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${exercise.localCategory()}  ·  ${com.workoutplus.app.util.ltr(exercise.localPrescription())}  ·  ${com.workoutplus.app.util.ltr(exercise.localRestText())} ${stringResource(R.string.rest_label).lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (supersetLabel != null) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.superset_group, supersetLabel),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            if (showQuickLog) {
                IconButton(onClick = onQuickLog) {
                    Icon(Icons.Filled.Bolt, contentDescription = stringResource(R.string.same_as_suggested), tint = Color(0xFF4CAF50))
                }
            }
            when {
                done >= planned && done > 0 -> Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50))
                done > 0 -> Text("$done/$planned", color = Color(0xFF4CAF50), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                logged -> Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.logged), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RestBar(appVm: AppViewModel) {
    val engine by appVm.engineState.collectAsState()
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(engine.restEndsAt) {
        while (true) {
            now = System.currentTimeMillis()
            delay(500)
        }
    }
    val end = engine.restEndsAt ?: return
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        engine.upNext?.let { hop ->
            Text(
                if (engine.upNextIsSuperset) stringResource(R.string.superset_now, hop) else stringResource(R.string.up_next, hop),
                style = MaterialTheme.typography.labelMedium,
                color = if (engine.upNextIsSuperset) Color(0xFF00BCD4) else Color(0xFFFF9800)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { appVm.engine.adjustRest(-15) }) { Text("−15") }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.rest_label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    formatClock(((end - now) / 1000).toInt().coerceAtLeast(0)),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF4CAF50)
                )
            }
            OutlinedButton(onClick = { appVm.engine.adjustRest(15) }) { Text("+15") }
            TextButton(onClick = { appVm.engine.stopRest() }) { Text(stringResource(R.string.skip)) }
        }
    }
}

@Composable
private fun BottomBar(
    isLive: Boolean,
    anotherActive: Boolean,
    startDate: Long?,
    onStart: () -> Unit,
    onDiscard: () -> Unit,
    onFinish: () -> Unit,
) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(isLive, startDate) {
        while (isLive) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        when {
            isLive -> Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.in_progress), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (startDate != null) {
                        Text(formatElapsed(now - startDate), style = MaterialTheme.typography.titleLarge)
                    }
                }
                OutlinedButton(onClick = onDiscard) { Text(stringResource(R.string.discard)) }
                Spacer(Modifier.width(10.dp))
                Button(onClick = onFinish) { Text(stringResource(R.string.finish)) }
            }
            anotherActive -> Text(
                stringResource(R.string.another_workout_in_progress),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            else -> Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.start_workout))
            }
        }
    }
}
