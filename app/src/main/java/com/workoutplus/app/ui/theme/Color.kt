package com.workoutplus.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.workoutplus.app.domain.model.CategoryMap

val Blue80 = Color(0xFFAECBFA)
val BlueGrey80 = Color(0xFFB0BEC5)
val LightBlue80 = Color(0xFFB3E5FC)
val Red80 = Color(0xFFEF9A9A)
val Blue40 = Color(0xFF2563EB)
val BlueGrey40 = Color(0xFF546E7A)
val LightBlue40 = Color(0xFF0288D1)
val Red40 = Color(0xFFB3261E)

/** A stable colour per muscle-group tag, after folding synonyms. */
fun categoryColor(raw: String): Color = when (CategoryMap.canonical(raw).lowercase()) {
    "legs" -> Color(0xFF3F51B5)              // indigo
    "back" -> Color(0xFF2196F3)              // blue
    "chest" -> Color(0xFFF44336)             // red
    "shoulders" -> Color(0xFFFF9800)         // orange
    "arms" -> Color(0xFF9C27B0)              // purple
    "core" -> Color(0xFF009688)              // teal
    "posture", "upper back" -> Color(0xFF4CAF50) // green
    "forearms" -> Color(0xFF795548)          // brown
    "calves" -> Color(0xFF00BFA5)            // mint
    "grip" -> Color(0xFF00BCD4)              // cyan
    "mobility" -> Color(0xFFFFEB3B)          // yellow
    "posterior chain" -> Color(0xFFE91E63)   // pink
    else -> Color(0xFF9E9E9E)                // gray
}
