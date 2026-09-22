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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.navigation.NavHostController
import com.workoutplus.app.R
import com.workoutplus.app.data.local.entity.LibraryExercise
import com.workoutplus.app.domain.i18n.localizeLibraryName
import com.workoutplus.app.domain.i18n.localizeLibraryNote
import com.workoutplus.app.domain.model.CategoryMap
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.AppCard
import com.workoutplus.app.ui.components.CachedAsyncImage
import com.workoutplus.app.ui.components.appSurface
import com.workoutplus.app.ui.navigation.Screen
import com.workoutplus.app.ui.theme.categoryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(navController: NavHostController, appVm: AppViewModel) {
    val items by appVm.libraryExercises.collectAsState()
    var selected by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }

    val order = CategoryMap.canonicalOrder
    val filtered = items
        .filter { selected == null || it.category == selected }
        .filter {
            val q = search.trim()
            q.isEmpty() || localizeLibraryName(it).contains(q, true) ||
                (it.nameFa ?: "").contains(q, true) || (it.nameEn ?: "").contains(q, true)
        }
        .sortedWith(compareBy({ order.indexOf(it.category).let { i -> if (i < 0) 99 else i } }, { localizeLibraryName(it) }))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_exercises), fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.LibraryEdit.create(Screen.LibraryEdit.NEW)) }) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.library_add))
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                singleLine = true,
                placeholder = { Text(stringResource(R.string.library_search)) }
            )
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryChip(stringResource(R.string.library_all), selected == null, MaterialTheme.colorScheme.primary) {
                    selected = null
                }
                order.forEach { cat ->
                    CategoryChip(com.workoutplus.app.domain.i18n.localizeCategory(cat), selected == cat, categoryColor(cat)) {
                        selected = if (selected == cat) null else cat
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.library_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        LibraryRow(item) {
                            navController.navigate(Screen.LibraryDetail.create(item.id))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, accent: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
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
private fun LibraryRow(item: LibraryExercise, onClick: () -> Unit) {
    AppCard(onClick = onClick, accent = categoryColor(item.category), contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .appSurface(RoundedCornerShape(12.dp))
            ) {
                val image = item.allImages().firstOrNull()
                if (image != null) {
                    CachedAsyncImage(image, Modifier.fillMaxSize())
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("—", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(localizeLibraryName(item), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(categoryColor(item.category)))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        com.workoutplus.app.domain.i18n.localizeCategory(item.category),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                localizeLibraryNote(item)?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}
