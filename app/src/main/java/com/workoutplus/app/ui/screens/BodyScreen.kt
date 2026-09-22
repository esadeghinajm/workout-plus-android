package com.workoutplus.app.ui.screens

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.workoutplus.app.R
import com.workoutplus.app.data.PhotoStore
import com.workoutplus.app.data.local.entity.BodyStat
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.Dates
import com.workoutplus.app.ui.components.appSurface
import com.workoutplus.app.ui.components.WheelPicker
import com.workoutplus.app.util.Fmt
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodyScreen(appVm: AppViewModel) {
    val context = LocalContext.current
    val stats by appVm.bodyStats.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var showCompare by remember { mutableStateOf(false) }
    var viewer by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_body)) },
                navigationIcon = {
                    IconButton(onClick = { showCompare = true }) {
                        Icon(Icons.Filled.Compare, contentDescription = stringResource(R.string.compare_photos))
                    }
                },
                actions = {
                    IconButton(onClick = { showAdd = true }) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_entry_plus))
                    }
                }
            )
        }
    ) { padding ->
        if (stats.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.no_body_entries), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.no_body_entries_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { showAdd = true }) { Text(stringResource(R.string.add_entry)) }
                }
            }
        } else {
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(stats, key = { it.id }) { stat ->
                    Row(
                        Modifier.fillMaxWidth().appSurface().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PhotoThumb(stat.photoFilename) { stat.photoFilename?.let { viewer = it } }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stat.weightKg?.let { com.workoutplus.app.util.ltr("${Fmt.one(it)} kg") } ?: "—", style = MaterialTheme.typography.titleMedium)
                                stat.waistCm?.let {
                                    Spacer(Modifier.width(6.dp))
                                    Text(com.workoutplus.app.util.ltr("· ${Fmt.one(it)} cm"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(Dates.mediumDate(stat.date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (stat.note.isNotEmpty()) {
                                Text(stat.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                        IconButton(onClick = {
                            PhotoStore.delete(context, stat.photoFilename)
                            appVm.deleteBodyStat(stat)
                        }) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete)) }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddBodyStatSheet(appVm = appVm, onDismiss = { showAdd = false })
    }
    if (showCompare) {
        PhotoCompareDialog(stats = stats, onDismiss = { showCompare = false })
    }
    viewer?.let { filename ->
        AlertDialog(
            onDismissRequest = { viewer = null },
            confirmButton = { TextButton(onClick = { viewer = null }) { Text(stringResource(R.string.close)) } },
            title = null,
            text = {
                val bmp = remember(filename) { PhotoStore.load(context, filename) }
                if (bmp != null) Image(bitmap = bmp.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit)
            }
        )
    }
}

@Composable
fun PhotoThumb(filename: String?, onClick: () -> Unit) {
    val context = LocalContext.current
    val bmp = remember(filename) { PhotoStore.load(context, filename) }
    Box(
        Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .clickable(enabled = bmp != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(bitmap = bmp.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Text("—", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBodyStatSheet(appVm: AppViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var date by remember { mutableStateOf(System.currentTimeMillis()) }
    var includeWeight by remember { mutableStateOf(true) }
    var includeWaist by remember { mutableStateOf(true) }
    var weight by remember { mutableStateOf(70.0) }
    var waist by remember { mutableStateOf(80.0) }
    var note by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val weightChoices = remember { (300..2000).map { it / 10.0 } }
    val waistChoices = remember { (110..260).map { it / 2.0 } }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) pickedUri = uri
    }

    val stats by appVm.bodyStats.collectAsState()
    LaunchedEffect(Unit) {
        stats.firstOrNull { it.weightKg != null }?.weightKg?.let { weight = it }
        stats.firstOrNull { it.waistCm != null }?.waistCm?.let { waist = it }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp).height(640.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(stringResource(R.string.new_entry), style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = date }
                DatePickerDialog(context, { _, y, m, d ->
                    cal.set(y, m, d)
                    date = cal.timeInMillis
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }) { Text("${stringResource(R.string.date)}: ${Dates.mediumDate(date)}") }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = includeWeight, onCheckedChange = { includeWeight = it })
                Text(stringResource(R.string.log_weight))
            }
            if (includeWeight) {
                WheelPicker(
                    items = weightChoices.map { Fmt.one(it) },
                    selectedIndex = weightChoices.indexOfFirst { it >= weight }.coerceAtLeast(0),
                    onSelected = { weight = weightChoices[it] },
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = includeWaist, onCheckedChange = { includeWaist = it })
                Text(stringResource(R.string.log_waist))
            }
            if (includeWaist) {
                WheelPicker(
                    items = waistChoices.map { Fmt.one(it) },
                    selectedIndex = waistChoices.indexOfFirst { it >= waist }.coerceAtLeast(0),
                    onSelected = { waist = waistChoices[it] },
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { pickImage.launch("image/*") }) { Text(stringResource(R.string.library)) }
                if (pickedUri != null) {
                    Text(stringResource(R.string.progress_photo) + " ✓")
                    TextButton(onClick = { pickedUri = null }) { Text(stringResource(R.string.remove_photo)) }
                }
            }
            OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text(stringResource(R.string.note_how_feeling)) })
            Button(
                onClick = {
                    val filename = pickedUri?.let { PhotoStore.save(context, it) }
                    appVm.insertBodyStat(
                        BodyStat(
                            id = UUID.randomUUID().toString(),
                            date = date,
                            weightKg = if (includeWeight) weight else null,
                            waistCm = if (includeWaist) waist else null,
                            photoFilename = filename,
                            note = note.trim()
                        )
                    )
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.save)) }
        }
    }
}

@Composable
private fun PhotoCompareDialog(stats: List<BodyStat>, onDismiss: () -> Unit) {
    val withPhotos = remember(stats) { stats.filter { it.photoFilename != null }.sortedBy { it.date } }
    var left by remember { mutableStateOf(0f) }
    var right by remember { mutableStateOf((withPhotos.size - 1).coerceAtLeast(0).toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.compare)) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) } },
        text = {
            if (withPhotos.size < 2) {
                Text(stringResource(R.string.need_two_photos_desc))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ComparePane(withPhotos.getOrNull(left.toInt()), Modifier.weight(1f))
                        ComparePane(withPhotos.getOrNull(right.toInt()), Modifier.weight(1f))
                    }
                    Text(stringResource(R.string.before), style = MaterialTheme.typography.labelSmall)
                    Slider(value = left, onValueChange = { left = it }, valueRange = 0f..(withPhotos.size - 1).toFloat(), steps = (withPhotos.size - 2).coerceAtLeast(0))
                    Text(stringResource(R.string.after), style = MaterialTheme.typography.labelSmall)
                    Slider(value = right, onValueChange = { right = it }, valueRange = 0f..(withPhotos.size - 1).toFloat(), steps = (withPhotos.size - 2).coerceAtLeast(0))
                }
            }
        }
    )
}

@Composable
private fun ComparePane(stat: BodyStat?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bmp = remember(stat?.photoFilename) { PhotoStore.load(context, stat?.photoFilename) }
    Column(modifier) {
        Box(
            Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) Image(bitmap = bmp.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        }
        if (stat != null) {
            Text(Dates.mediumDate(stat.date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                com.workoutplus.app.util.ltr(listOfNotNull(stat.weightKg?.let { "${Fmt.one(it)} kg" }, stat.waistCm?.let { "${Fmt.one(it)} cm" }).joinToString(" · ")),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
