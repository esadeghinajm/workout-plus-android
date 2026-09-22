package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.workoutplus.app.R
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.data.service.EnergyProfile
import com.workoutplus.app.data.service.Stall
import com.workoutplus.app.data.service.StallService
import com.workoutplus.app.data.service.resolvedBodyweightKg
import com.workoutplus.app.domain.model.CategoryMap
import com.workoutplus.app.domain.model.ExerciseMath
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.BarRow
import com.workoutplus.app.ui.components.appSurface
import com.workoutplus.app.ui.components.Dates
import com.workoutplus.app.ui.components.HorizontalBars
import com.workoutplus.app.ui.components.LineChart
import com.workoutplus.app.ui.components.LinePoint
import com.workoutplus.app.ui.components.VBar
import com.workoutplus.app.ui.components.VerticalBars
import com.workoutplus.app.domain.i18n.localizeCategory
import com.workoutplus.app.domain.i18n.localizeExerciseName
import com.workoutplus.app.ui.theme.categoryColor
import com.workoutplus.app.util.Fmt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class VolumeMetric { SETS, VOLUME }
private enum class VolumeMode { BY_MUSCLE, BY_WEEK }
private enum class ExerciseMetric { TOP_WEIGHT, VOLUME }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    appVm: AppViewModel,
    onOpenExport: () -> Unit,
) {
    val sessions by appVm.sessions.collectAsState()
    val stats by appVm.bodyStats.collectAsState()

    var selectedExercise by remember { mutableStateOf<String?>(null) }
    var metric by remember { mutableStateOf(ExerciseMetric.TOP_WEIGHT) }
    var volumeMetric by remember { mutableStateOf(VolumeMetric.SETS) }
    var volumeMode by remember { mutableStateOf(VolumeMode.BY_MUSCLE) }
    var window by remember { mutableStateOf(8) }

    val exerciseNames = remember(sessions) {
        sessions.flatMap { it.workingSets }
            .filter { !it.isTimed }
            .map { ExerciseMath.canonicalName(it.exerciseName) }
            .toSortedSet().toList()
    }
    if (selectedExercise == null || selectedExercise !in exerciseNames) {
        selectedExercise = exerciseNames.firstOrNull()
    }

    val bodyPoints = remember(stats) {
        stats.filter { it.weightKg != null }.sortedBy { it.date }
            .map { LinePoint(it.date.toFloat(), it.weightKg!!.toFloat()) }
    }
    val waistPoints = remember(stats) {
        stats.filter { it.waistCm != null }.sortedBy { it.date }
            .map { LinePoint(it.date.toFloat(), it.waistCm!!.toFloat()) }
    }

    val exercisePoints = remember(sessions, stats, selectedExercise, metric) {
        computeExercisePoints(sessions, stats, selectedExercise, metric)
    }

    val muscleRows = remember(sessions, window, volumeMetric) {
        computeMuscleRows(sessions, window, volumeMetric)
    }
    val weekBars = remember(sessions, window, volumeMetric) {
        computeWeekBars(sessions, window, volumeMetric)
    }
    val mixedVocabulary = remember(sessions) {
        sessions.any { s -> s.workingSets.any { CategoryMap.canonical(it.category, it.exerciseName) != it.category } }
    }
    val stalls = remember(sessions, stats) { StallService.stalls(sessions, stats) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.progress_title)) },
                actions = { TextButton(onClick = onOpenExport) { Text(stringResource(R.string.export_data)) } }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                ProgressSection(stringResource(R.string.bodyweight_title)) {
                    if (bodyPoints.size < 2) {
                        Hint(stringResource(R.string.log_two_weigh_ins))
                    } else {
                        LineChart(bodyPoints)
                        val diff = bodyPoints.last().y - bodyPoints.first().y
                        val sign = if (diff >= 0) "+" else ""
                        Labeled(stringResource(R.string.change), com.workoutplus.app.util.ltr("$sign${Fmt.one(diff.toDouble())} kg"))
                    }
                }
            }

            item {
                ProgressSection(stringResource(R.string.waist_title)) {
                    if (waistPoints.size < 2) {
                        Hint(stringResource(R.string.log_two_waist))
                    } else {
                        LineChart(waistPoints)
                        val diff = waistPoints.last().y - waistPoints.first().y
                        val sign = if (diff >= 0) "+" else ""
                        Labeled(stringResource(R.string.change), com.workoutplus.app.util.ltr("$sign${Fmt.one(diff.toDouble())} cm"))
                    }
                }
            }

            item {
                ProgressSection(stringResource(R.string.exercise_progress)) {
                    if (exerciseNames.isEmpty()) {
                        Hint(stringResource(R.string.finished_workouts_hint))
                    } else {
                        PickerRow(
                            label = stringResource(R.string.exercise_picker),
                            options = exerciseNames,
                            selected = selectedExercise,
                            display = { localizeExerciseName(it) },
                            onSelect = { selectedExercise = it }
                        )
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            listOf(ExerciseMetric.TOP_WEIGHT, ExerciseMetric.VOLUME).forEachIndexed { i, m ->
                                SegmentedButton(
                                    selected = metric == m,
                                    onClick = { metric = m },
                                    shape = SegmentedButtonDefaults.itemShape(i, 2)
                                ) {
                                    Text(
                                        stringResource(if (m == ExerciseMetric.TOP_WEIGHT) R.string.metric_top_weight else R.string.metric_volume_kg),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                        if (selectedExercise != null && metric == ExerciseMetric.TOP_WEIGHT &&
                            ExerciseMath.nameImpliesBodyweight(selectedExercise!!)
                        ) {
                            Hint(
                                if (exercisePoints.useEffectiveLoad) stringResource(R.string.effective_load_caption)
                                else stringResource(R.string.assist_caption)
                            )
                        }
                        when {
                            selectedExercise == null -> Hint(stringResource(R.string.choose_exercise_above))
                            exercisePoints.points.size < 2 -> Hint(stringResource(R.string.not_enough_data))
                            else -> LineChart(exercisePoints.points)
                        }
                    }
                }
            }

            item {
                ProgressSection(stringResource(R.string.weekly_volume)) {
                    if (muscleRows.isEmpty()) {
                        Hint(stringResource(R.string.finished_workouts_volume))
                    } else {
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            listOf(VolumeMode.BY_MUSCLE, VolumeMode.BY_WEEK).forEachIndexed { i, m ->
                                SegmentedButton(selected = volumeMode == m, onClick = { volumeMode = m }, shape = SegmentedButtonDefaults.itemShape(i, 2)) {
                                    Text(stringResource(if (m == VolumeMode.BY_MUSCLE) R.string.by_muscle else R.string.by_week), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SingleChoiceSegmentedButtonRow(Modifier.weight(1f)) {
                                listOf(VolumeMetric.SETS, VolumeMetric.VOLUME).forEachIndexed { i, m ->
                                    SegmentedButton(selected = volumeMetric == m, onClick = { volumeMetric = m }, shape = SegmentedButtonDefaults.itemShape(i, 2)) {
                                        Text(stringResource(if (m == VolumeMetric.SETS) R.string.metric_sets else R.string.metric_volume), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            PickerRow(
                                label = stringResource(R.string.window_label),
                                options = listOf(4, 8, 12),
                                selected = window,
                                display = { stringResource(R.string.weeks_n, it) },
                                onSelect = { window = it }
                            )
                        }
                        when (volumeMode) {
                            VolumeMode.BY_MUSCLE -> {
                                HorizontalBars(muscleRows.map { BarRow(localizeCategory(it.category), it.perWeek.toFloat(), categoryColor(it.category)) })
                                Hint(stringResource(if (volumeMetric == VolumeMetric.SETS) R.string.sets_per_week_caption else R.string.volume_per_week_caption, window))
                            }
                            VolumeMode.BY_WEEK -> {
                                val avg = if (weekBars.isEmpty()) 0f else weekBars.map { it.value }.average().toFloat()
                                VerticalBars(weekBars, average = avg)
                                Hint(stringResource(R.string.week_total_caption, stringResource(if (volumeMetric == VolumeMetric.SETS) R.string.hard_sets else R.string.volume_label)))
                            }
                        }
                        if (mixedVocabulary) {
                            Text(stringResource(R.string.mixed_vocabulary), style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF9800))
                        }
                    }
                }
            }

            if (stalls.isNotEmpty()) {
                item {
                    ProgressSection(stringResource(R.string.possible_stalls)) {
                        stalls.forEach { s -> StallRow(s) }
                    }
                }
            }

            item {
                ProgressSection(stringResource(R.string.summary)) {
                    Labeled(stringResource(R.string.total_workouts), "${sessions.size}")
                    Labeled(stringResource(R.string.body_entries), "${stats.size}")
                    sessions.maxByOrNull { it.session.date }?.let {
                        Labeled(stringResource(R.string.last_workout), Dates.mediumDate(it.session.date))
                    }
                }
            }
        }
    }
}

private data class ExercisePoints(val points: List<LinePoint>, val useEffectiveLoad: Boolean)

private fun computeExercisePoints(
    sessions: List<WorkoutSessionWithSets>,
    stats: List<BodyStat>,
    name: String?,
    metric: ExerciseMetric,
): ExercisePoints {
    if (name == null) return ExercisePoints(emptyList(), false)
    val names = ExerciseMath.namesForHistory(name)
    val usesBodyweight = ExerciseMath.nameImpliesBodyweight(name)
    val out = mutableListOf<LinePoint>()
    var usedEffective = false
    sessions.sortedBy { it.session.date }.forEach { session ->
        val matching = session.workingSets.filter { names.contains(it.exerciseName) }
        if (matching.isEmpty()) return@forEach
        val value = when (metric) {
            ExerciseMetric.TOP_WEIGHT -> {
                val bw = session.resolvedBodyweightKg(stats)
                if (usesBodyweight && bw != null) {
                    usedEffective = true
                    matching.maxOf { ExerciseMath.effectiveLoad(it.weightKg, it.resolvedIsAssisted, bw) }
                } else {
                    val assisted = matching.first().resolvedIsAssisted
                    if (assisted) matching.minOf { it.weightKg } else matching.maxOf { it.weightKg }
                }
            }
            ExerciseMetric.VOLUME -> matching.sumOf { if (it.resolvedIsAssisted) 0.0 else it.weightKg * it.reps }
        }
        out.add(LinePoint(session.session.date.toFloat(), value.toFloat()))
    }
    return ExercisePoints(out, usedEffective)
}

private data class MuscleRow(val category: String, val perWeek: Double)
private data class WeekBar(val week: Long, val value: Double)

private fun computeMuscleRows(
    sessions: List<WorkoutSessionWithSets>,
    window: Int,
    metric: VolumeMetric,
): List<MuscleRow> {
    val thisWeek = Dates.weekStart(System.currentTimeMillis())
    val start = Dates.addWeeks(thisWeek, -(window - 1))
    val byCat = HashMap<String, Double>()
    sessions.filter { it.session.date >= start }.forEach { session ->
        session.workingSets.forEach { e ->
            val v = if (metric == VolumeMetric.SETS) 1.0 else if (e.resolvedIsAssisted) 0.0 else e.weightKg * e.reps
            val cat = CategoryMap.canonical(e.category, e.exerciseName)
            byCat[cat] = (byCat[cat] ?: 0.0) + v
        }
    }
    return byCat.map { MuscleRow(it.key, it.value / window) }.sortedByDescending { it.perWeek }
}

private fun computeWeekBars(
    sessions: List<WorkoutSessionWithSets>,
    window: Int,
    metric: VolumeMetric,
): List<VBar> {
    val thisWeek = Dates.weekStart(System.currentTimeMillis())
    val start = Dates.addWeeks(thisWeek, -(window - 1))
    val byWeek = HashMap<Long, Double>()
    sessions.filter { it.session.date >= start }.forEach { session ->
        val week = Dates.weekStart(session.session.date)
        session.workingSets.forEach { e ->
            val v = if (metric == VolumeMetric.SETS) 1.0 else if (e.resolvedIsAssisted) 0.0 else e.weightKg * e.reps
            byWeek[week] = (byWeek[week] ?: 0.0) + v
        }
    }
    val fmt = SimpleDateFormat("d/M", Locale.getDefault())
    return byWeek.entries.sortedBy { it.key }.map { VBar(fmt.format(Date(it.key)), it.value.toFloat()) }
}

@Composable
private fun ProgressSection(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().appSurface().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Labeled(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun <T> PickerRow(
    label: String,
    options: List<T>,
    selected: T?,
    display: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = { expanded = true }) {
                Text(selected?.let { display(it) } ?: stringResource(R.string.select_dots))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(display(opt)) },
                        onClick = { onSelect(opt); expanded = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun StallRow(s: Stall) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFFF9800))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(localizeExerciseName(s.exercise), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    if (s.isTimed) stringResource(R.string.stall_detail_reps, s.weight.toInt(), s.sessionCount)
                    else stringResource(R.string.stall_detail_kg, com.workoutplus.app.util.ltr(Fmt.one(s.weight)), if (s.isAssisted) stringResource(R.string.kg_assist) else stringResource(R.string.kg_plain), s.sessionCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            s.suggestedAction(context),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFFF9800).copy(alpha = 0.10f))
                .padding(8.dp)
        )
    }
}
