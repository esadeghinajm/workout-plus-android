package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.workoutplus.app.R
import com.workoutplus.app.domain.i18n.localizeLibraryName
import com.workoutplus.app.domain.i18n.localizeLibraryNote
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.appSurface
import com.workoutplus.app.ui.theme.categoryColor
import com.workoutplus.app.util.ltr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryDetailScreen(
    appVm: AppViewModel,
    id: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val items by appVm.libraryExercises.collectAsState()
    val item = items.firstOrNull { it.id == id }
    var confirmDelete by remember { mutableStateOf(false) }

    if (item == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("") }) }) { }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(localizeLibraryName(item), maxLines = 1) },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.library_edit))
                    }
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    com.workoutplus.app.domain.i18n.localizeCategory(item.category),
                    style = MaterialTheme.typography.labelMedium,
                    color = categoryColor(item.category),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(categoryColor(item.category).copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
                Spacer(Modifier.weight(1f))
                Text(
                    ltr(
                        if (item.isTimed) "${item.sets} × ${item.repLow}–${item.repHigh} ${stringResource(R.string.seconds_label)}"
                        else "${item.sets} × ${item.repLow}–${item.repHigh}"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (item.allImages().isNotEmpty()) {
                ExerciseImageSlideshow(item.allImages())
            }

            localizeLibraryNote(item)?.let { note ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .appSurface()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.tip), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(note, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text(
                stringResource(R.string.library_rest) + ": " + ltr("${item.restSeconds}s"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.library_delete_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    appVm.deleteLibraryExercise(item)
                    confirmDelete = false
                    onBack()
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
