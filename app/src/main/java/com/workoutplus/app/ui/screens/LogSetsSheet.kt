package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.workoutplus.app.data.engine.DraftSet
import com.workoutplus.app.data.service.PRResult
import com.workoutplus.app.data.service.PRService
import com.workoutplus.app.data.service.SetPrefill
import com.workoutplus.app.data.service.SetPrefillService
import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.WheelPicker
import com.workoutplus.app.ui.components.formatClock
import com.workoutplus.app.util.Fmt
import kotlinx.coroutines.delay

private val WEIGHTS: List<Double> = (0..600).map { it / 2.0 }
private val REPS: List<Int> = (0..60).toList()
private val SECONDS: List<Int> = (0..60).map { it * 5 }
private val QUICK_WEIGHTS: List<Double> = (300..2000).map { it / 10.0 }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSetsSheet(
    appVm: AppViewModel,
    planned: ExerciseTemplate,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val engine by appVm.engineState.collectAsState()
    val bodyStats by appVm.bodyStats.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val effective = appVm.engine.effective(planned)
    val usesBodyweight = effective.loadIsBodyweight && !effective.isTimed

    var sets by remember { mutableStateOf<List<DraftSet>>(emptyList()) }
    var selected by remember { mutableIntStateOf(0) }
    var prefill by remember { mutableStateOf<SetPrefill?>(null) }
    var showQuickWeight by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val p = appVm.prefill(context, effective)
        prefill = p
        val existing = appVm.engine.state.value.drafts[planned.id]
        sets = existing ?: p.sets
        selected = 0
        if (usesBodyweight && appVm.engine.resolveBodyweight(bodyStats) == null) {
            showQuickWeight = true
        }
    }

    val cachedBests = prefill?.bests ?: PRService.Bests()
    val prs: List<PRResult> by remember(sets) {
        derivedStateOf {
            PRService.check(
                old = cachedBests,
                isTimed = effective.isTimed,
                usesBodyweight = usesBodyweight,
                bodyweightKg = engine.resolvedBodyweightKg,
                draft = sets.filter { !it.isWarmup }
            )
        }
    }

    val suggestion = prefill?.suggestion
    val lastSummary = prefill?.lastSummary
    val allDone = sets.count { it.isDone } >= maxOf(effective.sets, 1)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .heightIn(max = 220.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestion?.let { s ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(10.dp)
                    ) {
                        Text(s.headline, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(s.detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (s.isReady && !effective.isTimed && s.baseWeight != null && s.probeWeight != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { sets = applyWeight(sets, s.probeWeight, true, s.baseWeight) }) {
                                    Text(stringResource(R.string.top_set_only), style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(onClick = { sets = applyWeight(sets, s.probeWeight, false, s.baseWeight) }) {
                                    Text(stringResource(R.string.all_sets_at, Fmt.one(s.probeWeight)), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
                if (prs.isNotEmpty()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFF9800).copy(alpha = 0.12f))
                            .padding(10.dp)
                    ) {
                        prs.forEach { pr ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFFFF9800), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    stringResource(R.string.pr_label, prKindLabel(pr.kind), Fmt.one(pr.value), Fmt.one(pr.previous)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFF9800)
                                )
                            }
                        }
                    }
                }
                lastSummary?.let {
                    Text(stringResource(R.string.last_time, com.workoutplus.app.util.ltr(it)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sets.forEachIndexed { i, s ->
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (i == selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .clickable { selected = i }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (s.isDone) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                            }
                            Text(
                                if (s.isWarmup) stringResource(R.string.warmup) else stringResource(R.string.set_number, workingNumber(sets, i)),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Text(chipSummary(s, effective.isTimed), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedButton(
                    onClick = {
                        val seed = sets.lastOrNull()
                        val new = if (seed == null) DraftSet()
                        else DraftSet(weightKg = seed.weightKg, reps = seed.reps, seconds = seed.seconds, isAssisted = seed.isAssisted)
                        sets = sets + new
                        selected = sets.lastIndex
                    }
                ) { Text("+") }
            }

            Spacer(Modifier.height(8.dp))

            if (sets.indices.contains(selected)) {
                val current = sets[selected]
                if (effective.isTimed) {
                    WheelPicker(
                        items = SECONDS.map { "$it" },
                        selectedIndex = (current.seconds / 5).coerceIn(0, SECONDS.lastIndex),
                        onSelected = { idx -> sets = sets.toMutableList().also { it[selected] = current.copy(seconds = SECONDS[idx]) } },
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                    Text(stringResource(R.string.seconds_label), modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                } else {
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(weightUnitLabel(current, usesBodyweight), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            WheelPicker(
                                items = WEIGHTS.map { Fmt.one(it) },
                                selectedIndex = (current.weightKg / 0.5).toInt().coerceIn(0, WEIGHTS.lastIndex),
                                onSelected = { idx -> sets = sets.toMutableList().also { it[selected] = current.copy(weightKg = WEIGHTS[idx]) } },
                                modifier = Modifier.fillMaxWidth().height(200.dp)
                            )
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.reps), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            WheelPicker(
                                items = REPS.map { "$it" },
                                selectedIndex = current.reps.coerceIn(0, REPS.lastIndex),
                                onSelected = { idx -> sets = sets.toMutableList().also { it[selected] = current.copy(reps = REPS[idx]) } },
                                modifier = Modifier.fillMaxWidth().height(200.dp)
                            )
                        }
                    }
                    if (usesBodyweight && engine.resolvedBodyweightKg != null) {
                        Text(
                            stringResource(R.string.total_load, Fmt.one(com.workoutplus.app.domain.model.ExerciseMath.effectiveLoad(current.weightKg, current.isAssisted, engine.resolvedBodyweightKg!!))),
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                SetOptions(
                    set = current,
                    usesBodyweight = usesBodyweight,
                    canRemove = sets.size > 1,
                    lastEffortLabel = prefill?.lastEffortLabel,
                    lastWorkingWeight = prefill?.lastWorkingWeight,
                    isTimed = effective.isTimed,
                    onWarmupChange = { v -> sets = sets.toMutableList().also { it[selected] = current.copy(isWarmup = v) } },
                    onAssistedChange = { v -> sets = sets.toMutableList().also { it[selected] = current.copy(isAssisted = v) } },
                    onRirChange = { v -> sets = sets.toMutableList().also { it[selected] = current.copy(rir = v) } },
                    onRemove = {
                        sets = sets.toMutableList().also { it.removeAt(selected) }
                        selected = selected.coerceAtMost(sets.lastIndex)
                    }
                )
            }

            FinishSetBar(
                appVm = appVm,
                effective = effective,
                sets = sets,
                selected = selected,
                allDone = allDone,
                onFinish = {
                    val updated = sets.toMutableList()
                    updated[selected] = updated[selected].copy(isDone = true, finishedAt = System.currentTimeMillis())
                    sets = updated
                    appVm.saveSets(
                        sets, planned.id,
                        if (appVm.settingsState.value.restTimerEnabled) effective.prescribedRest else null,
                        effective.name
                    )
                    selected = nextSelection(sets, selected, effective.sets)
                }
            )
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.done)) }
        }
    }

    if (showQuickWeight) {
        QuickWeighInDialog(
            initial = bodyStats.firstOrNull { it.weightKg != null }?.weightKg ?: 70.0,
            onDismiss = { showQuickWeight = false },
            onSave = { kg ->
                appVm.insertBodyStat(
                    com.workoutplus.app.data.local.entity.BodyStat(
                        id = java.util.UUID.randomUUID().toString(),
                        date = System.currentTimeMillis(),
                        weightKg = kg
                    )
                )
                appVm.engine.setResolvedBodyweight(kg)
                showQuickWeight = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetOptions(
    set: DraftSet,
    usesBodyweight: Boolean,
    canRemove: Boolean,
    lastEffortLabel: String?,
    lastWorkingWeight: Double?,
    isTimed: Boolean,
    onWarmupChange: (Boolean) -> Unit,
    onAssistedChange: (Boolean) -> Unit,
    onRirChange: (Int?) -> Unit,
    onRemove: () -> Unit,
) {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleChip(stringResource(R.string.warmup_set), set.isWarmup, if (set.isWarmup) Color(0xFFFF9800) else MaterialTheme.colorScheme.surfaceVariant) { onWarmupChange(!set.isWarmup) }
            if (usesBodyweight) {
                ToggleChip(stringResource(R.string.assisted), set.isAssisted, if (set.isAssisted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.surfaceVariant) { onAssistedChange(!set.isAssisted) }
            }
        }
        if (!set.isWarmup) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val options = listOf<Int?>(null, 3, 1, 0)
                val labels = listOf(
                    stringResource(R.string.effort_none),
                    stringResource(R.string.effort_easy),
                    stringResource(R.string.effort_hard),
                    stringResource(R.string.effort_max)
                )
                options.forEachIndexed { i, opt ->
                    SegmentedButton(
                        selected = set.rir == opt,
                        onClick = { onRirChange(opt) },
                        shape = SegmentedButtonDefaults.itemShape(i, options.size)
                    ) { Text(labels[i], style = MaterialTheme.typography.labelSmall) }
                }
            }
            Text(
                effortHint(set, lastEffortLabel, lastWorkingWeight, isTimed),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (canRemove) {
            TextButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.remove_this_set))
            }
        }
    }
}

@Composable
private fun FinishSetBar(
    appVm: AppViewModel,
    effective: ExerciseTemplate,
    sets: List<DraftSet>,
    selected: Int,
    allDone: Boolean,
    onFinish: () -> Unit,
) {
    val engine by appVm.engineState.collectAsState()
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(engine.restEndsAt) {
        while (true) {
            now = System.currentTimeMillis()
            delay(500)
        }
    }
    val restTimerEnabled = appVm.settingsState.collectAsState().value.restTimerEnabled

    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        engine.restEndsAt?.let { end ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.rest_label) + " " + formatClock(((end - now) / 1000).toInt().coerceAtLeast(0)), color = Color(0xFF4CAF50), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { appVm.engine.adjustRest(15) }) { Text("+15") }
                TextButton(onClick = { appVm.engine.stopRest() }) { Text(stringResource(R.string.skip)) }
            }
            engine.upNext?.let { hop ->
                Text(
                    if (engine.upNextIsSuperset) stringResource(R.string.superset_now, hop) else stringResource(R.string.up_next, hop),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (engine.upNextIsSuperset) Color(0xFF00BCD4) else Color(0xFFFF9800)
                )
            }
        }
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
            val s = sets.getOrNull(selected)
            val restText = com.workoutplus.app.util.ltr(effective.restText)
            val rest = if (restTimerEnabled) " · ${stringResource(R.string.rest_label).lowercase()} $restText" else ""
            val title = when {
                s == null -> stringResource(R.string.done)
                s.isDone -> stringResource(R.string.update_this_set) + rest
                s.isWarmup -> stringResource(R.string.warmup_done_with_rest, restText)
                else -> stringResource(R.string.finish_set_n, workingNumber(sets, selected), restText)
            }
            Text(title)
        }
        Text(
            if (allDone) stringResource(R.string.all_done_hint) else stringResource(R.string.finish_set_hint),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickWeighInDialog(initial: Double, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var index by remember { mutableIntStateOf(QUICK_WEIGHTS.indexOfFirst { it >= initial }.coerceAtLeast(0)) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quick_weigh_in)) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.quick_weigh_in_body), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                WheelPicker(
                    items = QUICK_WEIGHTS.map { Fmt.one(it) },
                    selectedIndex = index,
                    onSelected = { index = it },
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(QUICK_WEIGHTS[index]) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.skip)) } }
    )
}

@Composable
private fun ToggleChip(label: String, selected: Boolean, activeColor: Color, onClick: () -> Unit) {
    val bg = if (selected) activeColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    Text(
        label,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        style = MaterialTheme.typography.labelMedium
    )
}

private fun workingNumber(sets: List<DraftSet>, index: Int): Int =
    sets.take(index + 1).count { !it.isWarmup }

private fun chipSummary(s: DraftSet, isTimed: Boolean): String =
    com.workoutplus.app.util.ltr(if (isTimed) "${s.seconds}s" else "${Fmt.one(s.weightKg)}×${s.reps}")

@Composable
private fun weightUnitLabel(s: DraftSet, usesBodyweight: Boolean): String = when {
    !usesBodyweight -> stringResource(R.string.kg_plain)
    s.isAssisted -> stringResource(R.string.kg_assist)
    s.weightKg == 0.0 -> stringResource(R.string.bodyweight)
    else -> stringResource(R.string.kg_added)
}

@Composable
private fun effortHint(s: DraftSet, lastLabel: String?, lastWeight: Double?, isTimed: Boolean): String {
    val base = stringResource(R.string.effort_hint_base)
    val label = localizeEffort(lastLabel)
    if (label == null || lastWeight == null || isTimed) return base
    return when {
        s.weightKg > lastWeight -> stringResource(R.string.effort_hint_heavier, Fmt.one(lastWeight), label)
        s.weightKg < lastWeight -> stringResource(R.string.effort_hint_lighter, Fmt.one(lastWeight), label)
        else -> stringResource(R.string.effort_hint_same, label)
    }
}

@Composable
private fun localizeEffort(label: String?): String? = when (label) {
    null -> null
    "easy" -> stringResource(R.string.effort_display_easy)
    "hard" -> stringResource(R.string.effort_display_hard)
    "like a max" -> stringResource(R.string.effort_max)
    else -> label
}

private fun applyWeight(sets: List<DraftSet>, weight: Double, lastSetOnly: Boolean, base: Double): List<DraftSet> {
    val working = sets.indices.filter { !sets[it].isWarmup }
    if (working.isEmpty()) return sets
    val out = sets.toMutableList()
    working.forEach { i ->
        out[i] = out[i].copy(weightKg = SetPrefillService.snapWeight(if (lastSetOnly) base else weight))
    }
    if (lastSetOnly) {
        val last = working.last()
        out[last] = out[last].copy(weightKg = SetPrefillService.snapWeight(weight))
    }
    return out
}

private fun nextSelection(sets: List<DraftSet>, current: Int, plannedSets: Int): Int {
    sets.indices.firstOrNull { it > current && !sets[it].isDone }?.let { return it }
    if (sets.size < maxOf(plannedSets, 1)) return sets.lastIndex
    return sets.indices.firstOrNull { !sets[it].isDone } ?: current
}

@Composable
private fun prKindLabel(kind: PRResult.Kind): String = stringResource(
    when (kind) {
        PRResult.Kind.WEIGHT -> R.string.pr_kind_weight
        PRResult.Kind.EFFECTIVE_LOAD -> R.string.pr_kind_effective
        PRResult.Kind.REPS -> R.string.pr_kind_reps
        PRResult.Kind.VOLUME -> R.string.pr_kind_volume
        PRResult.Kind.DURATION -> R.string.pr_kind_duration
    }
)
