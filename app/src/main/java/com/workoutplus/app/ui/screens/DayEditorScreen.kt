package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.workoutplus.app.R
import com.workoutplus.app.data.local.entity.LibraryExercise
import com.workoutplus.app.data.toTemplate
import com.workoutplus.app.domain.i18n.localName
import com.workoutplus.app.domain.i18n.localizeCategory
import com.workoutplus.app.domain.i18n.localizeLibraryName
import com.workoutplus.app.domain.i18n.localPrescription
import com.workoutplus.app.domain.i18n.localizeWorkoutName
import com.workoutplus.app.domain.model.CategoryMap
import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.domain.model.Workout
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.AppCard
import com.workoutplus.app.ui.theme.categoryColor
import com.workoutplus.app.util.ltr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayEditorScreen(
    appVm: AppViewModel,
    planID: String,
    dayID: String,
    onBack: () -> Unit,
) {
    val plans by appVm.plans.collectAsState()
    val plan = plans.firstOrNull { it.id == planID }
    val day = plan?.workout(dayID)

    var showPicker by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var renameOpen by remember { mutableStateOf(false) }

    if (plan == null || day == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("") }) }) { }
        return
    }

    fun updateDay(newDay: Workout) {
        appVm.planStore.updatePlan(plan.copy(workouts = plan.workouts.map { if (it.id == day.id) newDay else it }))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(localizeWorkoutName(day.id, day.name), maxLines = 1, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                },
                actions = {
                    IconButton(onClick = { renameOpen = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.plan_rename))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (day.exercises.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.plan_no_exercises),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            itemsIndexed(day.exercises, key = { _, e -> e.id }) { index, ex ->
                AppCard(accent = categoryColor(ex.category)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(ex.localName(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                ltr(ex.localPrescription()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { editingIndex = index }) {
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.plan_exercise_settings), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            enabled = index > 0,
                            onClick = {
                                val list = day.exercises.toMutableList()
                                val tmp = list[index]; list[index] = list[index - 1]; list[index - 1] = tmp
                                updateDay(day.copy(exercises = list))
                            }
                        ) { Icon(Icons.Filled.ArrowUpward, contentDescription = stringResource(R.string.plan_move_up), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                        IconButton(
                            enabled = index < day.exercises.lastIndex,
                            onClick = {
                                val list = day.exercises.toMutableList()
                                val tmp = list[index]; list[index] = list[index + 1]; list[index + 1] = tmp
                                updateDay(day.copy(exercises = list))
                            }
                        ) { Icon(Icons.Filled.ArrowDownward, contentDescription = stringResource(R.string.plan_move_down), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                        IconButton(onClick = {
                            updateDay(day.copy(exercises = day.exercises.filterIndexed { i, _ -> i != index }))
                        }) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.plan_remove_exercise), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }

            item {
                OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.plan_add_exercise))
                }
            }
        }
    }

    if (showPicker) {
        LibraryPickerSheet(
            appVm = appVm,
            onDismiss = { showPicker = false },
            onPick = { item ->
                updateDay(day.copy(exercises = day.exercises + item.toTemplate()))
                showPicker = false
            }
        )
    }

    editingIndex?.let { index ->
        day.exercises.getOrNull(index)?.let { ex ->
            ExerciseConfigDialog(
                exercise = ex,
                onDismiss = { editingIndex = null },
                onSave = { updated ->
                    val list = day.exercises.toMutableList()
                    list[index] = updated
                    updateDay(day.copy(exercises = list))
                    editingIndex = null
                }
            )
        }
    }

    if (renameOpen) {
        var name by remember { mutableStateOf(day.name) }
        AlertDialog(
            onDismissRequest = { renameOpen = false },
            title = { Text(stringResource(R.string.plan_day_name)) },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    updateDay(day.copy(name = name.ifBlank { day.name }))
                    renameOpen = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { renameOpen = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryPickerSheet(
    appVm: AppViewModel,
    onDismiss: () -> Unit,
    onPick: (LibraryExercise) -> Unit,
) {
    val items by appVm.libraryExercises.collectAsState()
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val order = CategoryMap.canonicalOrder

    val filtered = items
        .filter { selected == null || it.category == selected }
        .filter {
            val q = search.trim()
            q.isEmpty() || (it.nameFa ?: "").contains(q, true) || (it.nameEn ?: "").contains(q, true)
        }
        .sortedWith(compareBy({ order.indexOf(it.category).let { i -> if (i < 0) 99 else i } }, { localizeLibraryName(it) }))

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.plan_add_exercise), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                singleLine = true,
                placeholder = { Text(stringResource(R.string.library_search)) }
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PickerChip(stringResource(R.string.library_all), selected == null, MaterialTheme.colorScheme.primary) { selected = null }
                order.forEach { cat ->
                    PickerChip(localizeCategory(cat), selected == cat, categoryColor(cat)) { selected = if (selected == cat) null else cat }
                }
            }
            LazyColumn(Modifier.height(420.dp), contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(filtered, key = { it.id }) { ex ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onPick(ex) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(categoryColor(ex.category)))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(localizeLibraryName(ex))
                            Text(
                                "${localizeCategory(ex.category)} · ${ltr("${ex.sets} × ${ex.repLow}–${ex.repHigh}")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.cancel)) }
        }
    }
}

@Composable
private fun PickerChip(label: String, selected: Boolean, accent: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Text(
        label,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) accent.copy(alpha = 0.9f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        color = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge
    )
}

@Composable
private fun ExerciseConfigDialog(
    exercise: ExerciseTemplate,
    onDismiss: () -> Unit,
    onSave: (ExerciseTemplate) -> Unit,
) {
    var sets by remember { mutableStateOf(exercise.sets.toString()) }
    var low by remember { mutableStateOf(exercise.repRangeLow.toString()) }
    var high by remember { mutableStateOf(exercise.repRangeHigh.toString()) }
    var rest by remember { mutableStateOf((exercise.restSeconds ?: exercise.prescribedRest).toString()) }
    var timed by remember { mutableStateOf(exercise.isTimed) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.plan_exercise_settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(exercise.localName(), fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.library_timed))
                    Spacer(Modifier.weight(1f))
                    Switch(checked = timed, onCheckedChange = { timed = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField(stringResource(R.string.library_sets), sets, Modifier.weight(1f)) { sets = it }
                    NumField(stringResource(R.string.library_rest), rest, Modifier.weight(1f)) { rest = it }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField(stringResource(R.string.library_rep_low), low, Modifier.weight(1f)) { low = it }
                    NumField(stringResource(R.string.library_rep_high), high, Modifier.weight(1f)) { high = it }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    exercise.copy(
                        sets = sets.toIntOrNull() ?: exercise.sets,
                        repRangeLow = low.toIntOrNull() ?: exercise.repRangeLow,
                        repRangeHigh = high.toIntOrNull() ?: exercise.repRangeHigh,
                        restSeconds = rest.toIntOrNull(),
                        isTimed = timed
                    )
                )
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
private fun NumField(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { c -> c.isDigit() }) },
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
