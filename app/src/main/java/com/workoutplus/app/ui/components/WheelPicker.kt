package com.workoutplus.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

/**
 * A compact vertical wheel. The centred row is the selection.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visibleCount: Int = 5,
    itemHeight: Dp = 40.dp,
) {
    if (items.isEmpty()) return
    val safeSelected = selectedIndex.coerceIn(0, items.lastIndex)
    val state = rememberLazyListState(initialFirstVisibleItemIndex = safeSelected)
    val fling = rememberSnapFlingBehavior(lazyListState = state)
    val horizontalPadding = itemHeight * ((visibleCount - 1) / 2)

    LazyColumn(
        state = state,
        flingBehavior = fling,
        modifier = modifier,
        contentPadding = PaddingValues(vertical = horizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        itemsIndexed(items) { i, label ->
            val isSelected = i == safeSelected
            Box(Modifier.height(itemHeight), contentAlignment = Alignment.Center) {
                Text(
                    label,
                    textAlign = TextAlign.Center,
                    style = if (isSelected) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }

    val centered by remember {
        derivedStateOf {
            val info = state.layoutInfo
            if (info.visibleItemsInfo.isEmpty()) return@derivedStateOf safeSelected
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs((it.offset + it.size / 2) - center) }?.index
                ?: safeSelected
        }
    }

    // Only report a change once the user has actually scrolled. Reporting the
    // computed centre before the list has been laid out used to fire
    // onSelected(0) on open and clobber the caller's initial value.
    var userScrolled by remember { mutableStateOf(false) }
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }
            .collect { scrolling -> if (scrolling) userScrolled = true }
    }

    LaunchedEffect(state) {
        snapshotFlow { centered }
            .distinctUntilChanged()
            .collect { idx ->
                if (userScrolled && idx != selectedIndex) onSelected(idx)
            }
    }

    LaunchedEffect(safeSelected) {
        if (!state.isScrollInProgress && state.firstVisibleItemIndex != safeSelected) {
            state.scrollToItem(safeSelected)
        }
    }
}
