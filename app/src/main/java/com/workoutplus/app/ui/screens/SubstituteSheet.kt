package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.workoutplus.app.R
import com.workoutplus.app.domain.model.ExerciseTemplate
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.domain.i18n.localName
import com.workoutplus.app.domain.i18n.localCategory
import com.workoutplus.app.domain.i18n.localPrescription
import com.workoutplus.app.ui.theme.categoryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubstituteSheet(
    appVm: AppViewModel,
    slot: ExerciseTemplate,
    onDismiss: () -> Unit,
) {
    val plans by appVm.plans.collectAsState()
    var search by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val candidates = remember(plans, slot.category) {
        val seen = HashSet<String>()
        val out = mutableListOf<ExerciseTemplate>()
        plans.forEach { p -> p.workouts.forEach { w -> w.exercises.forEach { e ->
            if (seen.add(e.name)) out.add(e)
        } } }
        out.sortedWith(compareBy({ if (it.category == slot.category) 0 else 1 }, { it.name }))
    }
    val filtered = if (search.isEmpty()) candidates
    else candidates.filter { it.name.contains(search, ignoreCase = true) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(stringResource(R.string.swap_exercise), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.swap_explainer, slot.localName()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(stringResource(R.string.exercise_picker)) }
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(Modifier.height(420.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(filtered, key = { it.id }) { ex ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                appVm.substitute(ex, slot.id)
                                onDismiss()
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(categoryColor(ex.category)))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(ex.localName())
                            Text(
                                "${ex.localCategory()} · ${ex.localPrescription()}",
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
