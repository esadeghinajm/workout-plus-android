package com.workoutplus.app.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object History : Screen("history")
    data object Progress : Screen("progress")
    data object Body : Screen("body")
    data object Plans : Screen("plans")
    data object ImportPlan : Screen("import_plan")
    data object Settings : Screen("settings")
    data object Export : Screen("export")

    data object WorkoutDetail : Screen("workout/{planId}/{workoutId}") {
        fun create(planId: String, workoutId: String) =
            "workout/${Uri.encode(planId)}/${Uri.encode(workoutId)}"
    }

    data object ExerciseDetail : Screen("exercise/{planId}/{workoutId}/{exerciseId}") {
        fun create(planId: String, workoutId: String, exerciseId: String) =
            "exercise/${Uri.encode(planId)}/${Uri.encode(workoutId)}/${Uri.encode(exerciseId)}"
    }

    data object SessionDetail : Screen("session/{sessionId}") {
        fun create(sessionId: String) = "session/${Uri.encode(sessionId)}"
    }
}
