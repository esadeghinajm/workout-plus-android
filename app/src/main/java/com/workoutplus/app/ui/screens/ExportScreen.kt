package com.workoutplus.app.ui.screens
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.workoutplus.app.R
import com.workoutplus.app.data.service.BackupFile
import com.workoutplus.app.data.service.BackupService
import com.workoutplus.app.data.service.ExportService
import com.workoutplus.app.ui.AppViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(appVm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val sessions by appVm.sessions.collectAsState()
    val stats by appVm.bodyStats.collectAsState()
    val plans by appVm.plans.collectAsState()

    var status by remember { mutableStateOf<String?>(null) }
    var restoreMessage by remember { mutableStateOf<String?>(null) }

    val restorePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) {
            restoreMessage = context.getString(R.string.no_file_selected)
            return@rememberLauncherForActivityResult
        }
        try {
            val text = context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() }
            if (text == null) {
                restoreMessage = context.getString(R.string.couldnt_read_file)
            } else {
                val backup = appVm.planStore.json.decodeFromString<BackupFile>(text)
                appVm.prepareRestore(backup) { r ->
                    restoreMessage = context.getString(R.string.restore_result, r.sessions, r.stats, r.plans)
                }
            }
        } catch (e: Exception) {
            restoreMessage = context.getString(R.string.restore_failed, e.message ?: "")
        }
        Unit
    }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.export_data)) }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Labeled(stringResource(R.string.workouts_label), "${sessions.size}")
            Labeled(stringResource(R.string.logged_sets), "${sessions.sumOf { it.sets.size }}")
            Labeled(stringResource(R.string.body_entries), "${stats.size}")

            Text("CSV", fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = {
                val csv = ExportService.setsCSV(sessions)
                shareText(context, "workout_sets.csv", csv)
            }) { Text(stringResource(R.string.share_workout_sets)) }
            OutlinedButton(onClick = {
                copy(context, ExportService.setsCSV(sessions))
                status = context.getString(R.string.workout_sets_copied)
            }) { Text(stringResource(R.string.copy_clipboard)) }
            Text(stringResource(R.string.sets_csv_note), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedButton(onClick = {
                shareText(context, "body_stats.csv", ExportService.bodyCSV(stats))
            }) { Text(stringResource(R.string.share_body_stats)) }
            OutlinedButton(onClick = {
                copy(context, ExportService.bodyCSV(stats))
                status = context.getString(R.string.body_stats_copied)
            }) { Text(stringResource(R.string.copy_clipboard)) }

            status?.let { Text(it, color = androidx.compose.ui.graphics.Color(0xFF4CAF50), style = MaterialTheme.typography.bodySmall) }

            Text(stringResource(R.string.full_backup), fontWeight = FontWeight.Bold)
            Button(onClick = {
                val backup = BackupService.makeBackup(plans, sessions, stats)
                shareText(context, "workout-plus-backup.json", appVm.planStore.json.encodeToString(backup))
            }) { Text(stringResource(R.string.prepare_backup)) }
            OutlinedButton(onClick = { restorePicker.launch(arrayOf("application/json", "text/*", "*/*")) }) {
                Text(stringResource(R.string.restore_backup))
            }
            restoreMessage?.let { Text(it, color = androidx.compose.ui.graphics.Color(0xFF4CAF50), style = MaterialTheme.typography.bodySmall) }
            Text(stringResource(R.string.backup_note), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Text(stringResource(R.string.export_privacy_note), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.done)) }
        }
    }
}

@Composable
private fun Labeled(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label)
        Spacer(Modifier.weight(1f))
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun copy(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Workout Plus", text))
}

private fun shareText(context: Context, filename: String, contents: String) {
    try {
        val dir = File(context.filesDir, "exports").apply { if (!exists()) mkdirs() }
        val file = File(dir, filename)
        file.writeText(contents)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (filename.endsWith(".json")) "application/json" else "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, filename))
    } catch (e: Exception) {
        // ignore
    }
}
