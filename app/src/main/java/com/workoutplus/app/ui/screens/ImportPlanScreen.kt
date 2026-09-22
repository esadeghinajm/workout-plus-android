package com.workoutplus.app.ui.screens
import kotlinx.serialization.decodeFromString

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.workoutplus.app.R
import com.workoutplus.app.data.service.PlanValidationException
import com.workoutplus.app.domain.model.Plan
import com.workoutplus.app.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportPlanScreen(appVm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var jsonText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingReplace by remember { mutableStateOf<Pair<Plan, String>?>(null) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) {
            error = context.getString(R.string.no_file_selected)
            return@rememberLauncherForActivityResult
        }
        try {
            val text = context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() }
            if (text == null) error = context.getString(R.string.couldnt_read_file) else finish(appVm, text, onReplace = { pendingReplace = it }, onError = { error = it })
        } catch (e: Exception) {
            error = context.getString(R.string.couldnt_read_file)
        }
        Unit
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.import_plan)) }) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.import_intro), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                modifier = Modifier.fillMaxWidth().height(280.dp),
                placeholder = { Text(stringResource(R.string.paste_json)) }
            )
            OutlinedButton(onClick = { filePicker.launch(arrayOf("application/json", "text/*", "*/*")) }) {
                Text(stringResource(R.string.import_from_file))
            }
            Button(
                onClick = {
                    finish(appVm, jsonText, onReplace = { pendingReplace = it }, onError = { error = it })
                },
                enabled = jsonText.isNotBlank()
            ) { Text(stringResource(R.string.import_)) }
            error?.let {
                Text(stringResource(R.string.problems), style = MaterialTheme.typography.titleSmall)
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onBack) { Text(stringResource(R.string.cancel)) }
        }
    }

    pendingReplace?.let { (existing, text) ->
        AlertDialog(
            onDismissRequest = { pendingReplace = null },
            title = { Text(stringResource(R.string.replace_plan, existing.name)) },
            text = { Text(stringResource(R.string.replace_message)) },
            confirmButton = {
                TextButton(onClick = {
                    try {
                        appVm.importPlan(text)
                        pendingReplace = null
                        onBack()
                    } catch (e: Exception) {
                        error = e.message
                        pendingReplace = null
                    }
                }) { Text(stringResource(R.string.replace), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { pendingReplace = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

private fun finish(
    appVm: AppViewModel,
    text: String,
    onReplace: (Pair<Plan, String>) -> Unit,
    onError: (String) -> Unit,
) {
    try {
        val decoded = appVm.planStore.json.decodeFromString<Plan>(text)
        val validated = com.workoutplus.app.data.service.PlanValidator.validated(decoded)
        val existing = appVm.planStore.wouldReplacePlan(validated.id)
        if (existing != null) {
            onReplace(validated to text)
            return
        }
        appVm.importPlan(text)
    } catch (e: PlanValidationException) {
        onError(e.message ?: "Invalid plan")
    } catch (e: Exception) {
        onError(e.message ?: "Couldn't import that plan")
    }
}
