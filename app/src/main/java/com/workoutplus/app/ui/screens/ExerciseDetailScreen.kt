package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.workoutplus.app.R
import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.CachedAsyncImage
import com.workoutplus.app.ui.components.appSurface
import com.workoutplus.app.domain.i18n.localName
import com.workoutplus.app.domain.i18n.localCategory
import com.workoutplus.app.domain.i18n.localFeel
import com.workoutplus.app.domain.i18n.localSteps
import com.workoutplus.app.domain.i18n.localTip
import com.workoutplus.app.domain.i18n.localPrescription
import com.workoutplus.app.domain.i18n.localRestText
import com.workoutplus.app.ui.theme.categoryColor
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    appVm: AppViewModel,
    planID: String,
    workoutID: String,
    exerciseID: String,
    onBack: () -> Unit,
) {
    val plans by appVm.plans.collectAsState()
    val engine by appVm.engineState.collectAsState()

    val workout = plans.firstOrNull { it.id == planID }?.workout(workoutID)
    val planned = workout?.exercises?.firstOrNull { it.id == exerciseID }
    if (planned == null || workout == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("") }, navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.cancel)) } }) }) { }
        return
    }

    val effective = appVm.engine.effective(planned)
    val isSubstituted = effective.id != planned.id
    val inWorkoutMode = appVm.engine.isRunning(com.workoutplus.app.data.ExerciseRef(planID, workoutID, planned)) &&
        (engine.workout?.exercises?.any { it.id == planned.id } == true)

    var showLogSheet by remember { mutableStateOf(false) }
    var showSubstitute by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(effective.localName()) }) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        effective.localCategory(),
                        style = MaterialTheme.typography.labelMedium,
                        color = categoryColor(effective.category),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(categoryColor(effective.category).copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    if (inWorkoutMode && appVm.engine.isLogged(planned.id)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.logged), tint = Color(0xFF4CAF50))
                        Spacer(Modifier.width(8.dp))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(com.workoutplus.app.util.ltr(effective.localPrescription()), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.rest_suffix, com.workoutplus.app.util.ltr(effective.localRestText())), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (isSubstituted) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.standing_in_for, planned.localName()), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { appVm.clearSubstitution(planned.id) }) { Text(stringResource(R.string.undo)) }
                    }
                }

                ExerciseImageSlideshow(effective.imageURLs)

                SectionCard(stringResource(R.string.where_you_feel_it), Icons.Filled.Place) {
                    Text(effective.localFeel(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.List, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.how_to_do_it), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    effective.localSteps().forEachIndexed { index, step ->
                        Row {
                            Box(
                                Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) { Text("${index + 1}", style = MaterialTheme.typography.labelMedium) }
                            Spacer(Modifier.width(10.dp))
                            Text(step)
                        }
                    }
                }

                SectionCard(stringResource(R.string.tip), Icons.Filled.Lightbulb) {
                    Text(effective.localTip(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (inWorkoutMode) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { showSubstitute = true }) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = stringResource(R.string.swap_exercise_label))
                    }
                    Button(onClick = { showLogSheet = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Edit, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(if (appVm.engine.isLogged(planned.id)) R.string.edit_sets else R.string.log_sets))
                    }
                }
            }
        }
    }

    if (showLogSheet) {
        LogSetsSheet(
            appVm = appVm,
            planned = planned,
            onDismiss = { showLogSheet = false }
        )
    }
    if (showSubstitute) {
        SubstituteSheet(
            appVm = appVm,
            slot = planned,
            onDismiss = { showSubstitute = false }
        )
    }
}

@Composable
private fun SectionCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .appSurface()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        content()
    }
}

@Composable
fun ExerciseImageSlideshow(imageURLs: List<String>, intervalMs: Long = 1200L) {
    val urls = remember(imageURLs) { imageURLs.filter { it.isNotBlank() } }
    var index by remember(urls) { mutableIntStateOf(0) }
    var autoAdvance by remember(urls) { mutableStateOf(true) }

    LaunchedEffect(urls, autoAdvance) {
        if (urls.size <= 1 || !autoAdvance) return@LaunchedEffect
        while (true) {
            delay(intervalMs)
            index = (index + 1) % urls.size
        }
    }

    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1.2f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        if (urls.isEmpty()) {
            Text(
                stringResource(R.string.no_image_available),
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            CachedAsyncImage(urls[index], Modifier.fillMaxSize())
            if (urls.size > 1) {
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    urls.indices.forEach { i ->
                        Box(
                            Modifier
                                .size(width = if (i == index) 16.dp else 7.dp, height = 7.dp)
                                .clip(CircleShape)
                                .background(if (i == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        )
                    }
                }
                TextButton(
                    onClick = { autoAdvance = !autoAdvance },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(if (autoAdvance) "❚❚" else "▶")
                }
            }
        }
    }
}
