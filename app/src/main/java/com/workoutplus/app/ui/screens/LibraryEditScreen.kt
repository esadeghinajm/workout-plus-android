package com.workoutplus.app.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.workoutplus.app.R
import com.workoutplus.app.data.PhotoStore
import com.workoutplus.app.data.local.entity.LibraryExercise
import com.workoutplus.app.domain.i18n.localizeCategory
import com.workoutplus.app.domain.model.CategoryMap
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.navigation.Screen
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryEditScreen(appVm: AppViewModel, id: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val items by appVm.libraryExercises.collectAsState()
    val existing = if (id == Screen.LibraryEdit.NEW) null else items.firstOrNull { it.id == id }

    var nameFa by remember(existing) { mutableStateOf(existing?.nameFa ?: "") }
    var nameEn by remember(existing) { mutableStateOf(existing?.nameEn ?: "") }
    var noteFa by remember(existing) { mutableStateOf(existing?.noteFa ?: "") }
    var noteEn by remember(existing) { mutableStateOf(existing?.noteEn ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: CategoryMap.canonicalOrder.first()) }
    var isTimed by remember(existing) { mutableStateOf(existing?.isTimed ?: false) }
    var setsText by remember(existing) { mutableStateOf((existing?.sets ?: 3).toString()) }
    var repLowText by remember(existing) { mutableStateOf((existing?.repLow ?: 10).toString()) }
    var repHighText by remember(existing) { mutableStateOf((existing?.repHigh ?: 15).toString()) }
    var restText by remember(existing) { mutableStateOf((existing?.restSeconds ?: 90).toString()) }
    var localImage by remember(existing) { mutableStateOf(existing?.localImage) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) localImage = PhotoStore.save(context, uri)
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp: Bitmap? ->
        if (bmp != null) localImage = PhotoStore.saveBitmap(context, bmp)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(if (existing == null) R.string.library_add else R.string.library_edit),
                        fontWeight = FontWeight.Bold
                    )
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = nameFa, onValueChange = { nameFa = it }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.library_name_fa)) }, singleLine = true)
            OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.library_name_en)) }, singleLine = true)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.library_category))
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { showCategoryMenu = true }) { Text(localizeCategory(category)) }
                DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                    CategoryMap.canonicalOrder.forEach { cat ->
                        DropdownMenuItem(text = { Text(localizeCategory(cat)) }, onClick = {
                            category = cat
                            showCategoryMenu = false
                        })
                    }
                }
            }

            OutlinedTextField(value = noteFa, onValueChange = { noteFa = it }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.library_note_fa)) }, minLines = 2)
            OutlinedTextField(value = noteEn, onValueChange = { noteEn = it }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.library_note_en)) }, minLines = 2)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.library_timed))
                Spacer(Modifier.weight(1f))
                Switch(checked = isTimed, onCheckedChange = { isTimed = it })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(stringResource(R.string.library_sets), setsText, Modifier.weight(1f)) { setsText = it }
                NumberField(stringResource(R.string.library_rest), restText, Modifier.weight(1f)) { restText = it }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(stringResource(R.string.library_rep_low), repLowText, Modifier.weight(1f)) { repLowText = it }
                NumberField(stringResource(R.string.library_rep_high), repHighText, Modifier.weight(1f)) { repHighText = it }
            }

            Text(stringResource(R.string.library_image), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { gallery.launch("image/*") }) { Text(stringResource(R.string.library_pick_gallery)) }
                OutlinedButton(onClick = { camera.launch(null) }) { Text(stringResource(R.string.library_pick_camera)) }
            }
            if (localImage != null) {
                TextButton(onClick = {
                    PhotoStore.delete(context, localImage)
                    localImage = null
                }) { Text(stringResource(R.string.library_remove_image), color = MaterialTheme.colorScheme.error) }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    if (nameFa.isBlank() && nameEn.isBlank()) {
                        error = context.getString(R.string.library_name_required)
                        return@Button
                    }
                    val base = existing ?: LibraryExercise(
                        id = UUID.randomUUID().toString(),
                        category = category,
                        isCustom = true,
                        seeded = false
                    )
                    val updated = base.copy(
                        category = category,
                        nameFa = nameFa.ifBlank { null },
                        nameEn = nameEn.ifBlank { null },
                        noteFa = noteFa.ifBlank { null },
                        noteEn = noteEn.ifBlank { null },
                        localImage = localImage,
                        isTimed = isTimed,
                        sets = setsText.toIntOrNull() ?: 3,
                        repLow = repLowText.toIntOrNull() ?: 10,
                        repHigh = repHighText.toIntOrNull() ?: 15,
                        restSeconds = restText.toIntOrNull() ?: 90,
                    )
                    if (existing == null) appVm.addLibraryExercise(updated) else appVm.updateLibraryExercise(updated)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.save)) }

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.cancel)) }
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { c -> c.isDigit() }) },
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
