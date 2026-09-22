package com.workoutplus.app.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Library : Screen("library")
    data object History : Screen("history")
    data object Progress : Screen("progress")
    data object Body : Screen("body")
    data object Run : Screen("run")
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

    data object LibraryDetail : Screen("library/{id}") {
        fun create(id: String) = "library/${Uri.encode(id)}"
    }

    data object LibraryEdit : Screen("library_edit/{id}") {
        fun create(id: String) = "library_edit/${Uri.encode(id)}"
        const val NEW = "__new__"
    }

    data object PlanBuilder : Screen("plan/{planId}") {
        fun create(planId: String) = "plan/${Uri.encode(planId)}"
    }

    data object DayEditor : Screen("plan/{planId}/day/{dayId}") {
        fun create(planId: String, dayId: String) = "plan/${Uri.encode(planId)}/day/${Uri.encode(dayId)}"
    }
}
