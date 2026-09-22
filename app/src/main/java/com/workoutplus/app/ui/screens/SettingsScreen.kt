package com.workoutplus.app.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.workoutplus.app.R
import com.workoutplus.app.data.BiologicalSex
import com.workoutplus.app.data.local.entity.SetEntry
import com.workoutplus.app.domain.i18n.localCategory
import com.workoutplus.app.domain.i18n.localName
import com.workoutplus.app.domain.i18n.localizeCategory
import com.workoutplus.app.domain.model.CategoryMap
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.Dates
import com.workoutplus.app.ui.components.WheelPicker
import com.workoutplus.app.ui.components.byteText
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appVm: AppViewModel,
    onBack: () -> Unit,
    onOpenExport: () -> Unit,
) {
    val context = LocalContext.current
    val settings by appVm.settingsState.collectAsState()
    val sessions by appVm.sessions.collectAsState()
    val plans by appVm.plans.collectAsState()
    val activeID by appVm.activePlanID.collectAsState()
    val activePlan = plans.firstOrNull { it.id == activeID } ?: appVm.activePlan

    var imageStats by remember { mutableStateOf(appVm.imageCache.stats()) }
    var warming by remember { mutableStateOf(false) }
    var showHeightDialog by remember { mutableStateOf(false) }
    var showSexMenu by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }
    var showRetagConfirm by remember { mutableStateOf(false) }
    var retagDone by remember { mutableStateOf<String?>(null) }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> appVm.setRestAlertsEnabled(granted) }

    val retagPreview = remember(sessions, activePlan.id) {
        CategoryMap.retag(sessions, activePlan, apply = false)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings)) }) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionTitle(stringResource(R.string.language))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val localeManager = context.getSystemService(LocaleManager::class.java)
                val current = localeManager?.applicationLocales
                val label = when {
                    current == null || current.isEmpty -> stringResource(R.string.language_system)
                    current.toLanguageTags().startsWith("fa") -> stringResource(R.string.language_persian)
                    else -> stringResource(R.string.language_english)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showLanguageMenu = true }) { Text(label) }
                    DropdownMenu(expanded = showLanguageMenu, onDismissRequest = { showLanguageMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.language_system)) },
                            onClick = {
                                localeManager?.applicationLocales = LocaleList.getEmptyLocaleList()
                                showLanguageMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.language_english)) },
                            onClick = {
                                localeManager?.applicationLocales = LocaleList.forLanguageTags("en")
                                showLanguageMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.language_persian)) },
                            onClick = {
                                localeManager?.applicationLocales = LocaleList.forLanguageTags("fa")
                                showLanguageMenu = false
                            }
                        )
                    }
                }
                Hint(stringResource(R.string.language_note))
            } else {
                Hint(stringResource(R.string.language_system_settings))
            }
            HorizontalDivider()

            SectionTitle(stringResource(R.string.rest_timer))
            SwitchRow(stringResource(R.string.start_rest_auto), settings.restTimerEnabled) {
                appVm.settings.setRestTimerEnabled(it)
            }
            SwitchRow(stringResource(R.string.notify_rest), settings.restAlertsEnabled, enabled = settings.restTimerEnabled) { wants ->
                if (wants) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        appVm.setRestAlertsEnabled(true)
                    }
                } else {
                    appVm.setRestAlertsEnabled(false)
                }
            }
            Hint(stringResource(R.string.rest_timer_note))

            HorizontalDivider()

            SectionTitle(stringResource(R.string.exercise_images))
            Labeled(stringResource(R.string.saved_on_phone), stringResource(R.string.images_bytes, imageStats.first, com.workoutplus.app.util.ltr(byteText(imageStats.second))))
            OutlinedButton(onClick = {
                warming = true
                appVm.prefetchImages(appVm.planStore.allImageURLs, onDone = {
                    imageStats = appVm.imageCache.stats()
                    warming = false
                })
            }, enabled = !warming) { Text(stringResource(if (warming) R.string.downloading else R.string.download_every_image)) }
            OutlinedButton(onClick = {
                appVm.imageCache.removeOrphans(appVm.planStore.allImageURLs)
                imageStats = appVm.imageCache.stats()
            }) { Text(stringResource(R.string.free_up_space)) }
            Hint(stringResource(R.string.images_note))

            HorizontalDivider()

            SectionTitle(stringResource(R.string.history_tags))
            if (retagDone != null) {
                Text(retagDone!!, color = androidx.compose.ui.graphics.Color(0xFF4CAF50), style = MaterialTheme.typography.bodySmall)
            } else if (retagPreview.total > 0) {
                Text(stringResource(R.string.retag_count, retagPreview.total), style = MaterialTheme.typography.bodySmall)
                retagPreview.changes.take(8).forEach {
                    Text(localizeRetagLine(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (retagPreview.changes.size > 8) {
                    Text(stringResource(R.string.and_more, retagPreview.changes.size - 8), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = { showRetagConfirm = true }) { Text(stringResource(R.string.retag_button)) }
            } else {
                Text(stringResource(R.string.tags_match), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Hint(stringResource(R.string.tags_note, activePlan.localName()))

            HorizontalDivider()

            SectionTitle(stringResource(R.string.about_you))
            Row(
                Modifier.fillMaxWidth().clickable { showHeightDialog = true }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.height))
                Spacer(Modifier.weight(1f))
                Text(if (settings.heightCm > 0) "${settings.heightCm.toInt()} cm" else stringResource(R.string.set_value), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = settings.birthDate ?: (System.currentTimeMillis() - 30L * 365 * 24 * 3600 * 1000) }
                DatePickerDialog(context, { _, y, m, d ->
                    val c = Calendar.getInstance()
                    c.set(y, m, d)
                    appVm.settings.setBirthDate(c.timeInMillis)
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }) { Text(stringResource(R.string.date_of_birth) + ": " + (settings.birthDate?.let { Dates.mediumDate(it) } ?: "—")) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.sex))
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { showSexMenu = true }) { Text(stringResource(settings.biologicalSex.labelRes())) }
                DropdownMenu(expanded = showSexMenu, onDismissRequest = { showSexMenu = false }) {
                    BiologicalSex.entries.forEach { sex ->
                        DropdownMenuItem(text = { Text(stringResource(sex.labelRes())) }, onClick = {
                            appVm.settings.setBiologicalSex(sex)
                            showSexMenu = false
                        })
                    }
                }
            }
            Hint(stringResource(R.string.metric_note))
            Hint(stringResource(R.string.profile_note))

            HorizontalDivider()

            SectionTitle(stringResource(R.string.data))
            OutlinedButton(onClick = onOpenExport) { Text(stringResource(R.string.export_backup)) }

            HorizontalDivider()
            SectionTitle(stringResource(R.string.privacy))
            Hint(stringResource(R.string.privacy_note))

            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.done)) }
        }
    }

    if (showHeightDialog) {
        val choices = remember { (120..220).toList() }
        var idx by remember { mutableIntStateOf(choices.indexOf(settings.heightCm.toInt()).coerceAtLeast(0)) }
        AlertDialog(
            onDismissRequest = { showHeightDialog = false },
            title = { Text(stringResource(R.string.height)) },
            text = {
                WheelPicker(
                    items = choices.map { "$it cm" },
                    selectedIndex = idx,
                    onSelected = { idx = it },
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    appVm.settings.setHeightCm(choices[idx].toDouble())
                    showHeightDialog = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { showHeightDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    if (showRetagConfirm) {
        AlertDialog(
            onDismissRequest = { showRetagConfirm = false },
            title = { Text(stringResource(R.string.retag_confirm_title, retagPreview.total)) },
            text = { Text(stringResource(R.string.retag_confirm_message)) },
            confirmButton = {
                TextButton(onClick = {
                    val changes = mutableListOf<SetEntry>()
                    val result = CategoryMap.retag(sessions, activePlan, apply = true) { _, entry, target ->
                        changes.add(entry.copy(category = target))
                    }
                    appVm.updateSets(changes)
                    retagDone = context.getString(R.string.retag_done, result.total, activePlan.localName())
                    showRetagConfirm = false
                }) { Text(stringResource(R.string.retag_button)) }
            },
            dismissButton = { TextButton(onClick = { showRetagConfirm = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Labeled(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label)
        Spacer(Modifier.weight(1f))
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

private fun localizeRetagLine(line: String): String {
    val parts = line.split(" \u2192 ")
    if (parts.size != 2) return line
    return "${localizeCategory(parts[0])} \u2192 ${localizeCategory(parts[1])}"
}

private fun BiologicalSex.labelRes(): Int = when (this) {
    BiologicalSex.MALE -> R.string.sex_male
    BiologicalSex.FEMALE -> R.string.sex_female
    BiologicalSex.UNSPECIFIED -> R.string.sex_unspecified
}
