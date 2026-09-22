package com.workoutplus.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.screens.BodyScreen
import com.workoutplus.app.ui.screens.DayEditorScreen
import com.workoutplus.app.ui.screens.ExerciseDetailScreen
import com.workoutplus.app.ui.screens.ExportScreen
import com.workoutplus.app.ui.screens.HistoryScreen
import com.workoutplus.app.ui.screens.HomeScreen
import com.workoutplus.app.ui.screens.ImportPlanScreen
import com.workoutplus.app.ui.screens.LibraryDetailScreen
import com.workoutplus.app.ui.screens.LibraryEditScreen
import com.workoutplus.app.ui.screens.LibraryScreen
import com.workoutplus.app.ui.screens.PlansScreen
import com.workoutplus.app.ui.screens.PlanBuilderScreen
import com.workoutplus.app.ui.screens.ProgressScreen
import com.workoutplus.app.ui.screens.RunScreen
import com.workoutplus.app.ui.screens.SessionDetailScreen
import com.workoutplus.app.ui.screens.SettingsScreen
import com.workoutplus.app.ui.screens.WorkoutDetailScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    appVm: AppViewModel,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Home.route,
) {
    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {

        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                appVm = appVm,
                onOpenWorkout = { planID, workoutID ->
                    navController.navigate(Screen.WorkoutDetail.create(planID, workoutID))
                }
            )
        }

        composable(Screen.Library.route) {
            LibraryScreen(navController = navController, appVm = appVm)
        }

        composable(
            route = Screen.LibraryDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            LibraryDetailScreen(
                appVm = appVm,
                id = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Screen.LibraryEdit.create(id)) }
            )
        }

        composable(
            route = Screen.LibraryEdit.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            LibraryEditScreen(
                appVm = appVm,
                id = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.WorkoutDetail.route,
            arguments = listOf(
                navArgument("planId") { type = NavType.StringType },
                navArgument("workoutId") { type = NavType.StringType }
            )
        ) { entry ->
            WorkoutDetailScreen(
                navController = navController,
                appVm = appVm,
                planID = entry.arguments?.getString("planId").orEmpty(),
                workoutID = entry.arguments?.getString("workoutId").orEmpty(),
            )
        }

        composable(
            route = Screen.ExerciseDetail.route,
            arguments = listOf(
                navArgument("planId") { type = NavType.StringType },
                navArgument("workoutId") { type = NavType.StringType },
                navArgument("exerciseId") { type = NavType.StringType }
            )
        ) { entry ->
            ExerciseDetailScreen(
                appVm = appVm,
                planID = entry.arguments?.getString("planId").orEmpty(),
                workoutID = entry.arguments?.getString("workoutId").orEmpty(),
                exerciseID = entry.arguments?.getString("exerciseId").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                navController = navController,
                appVm = appVm,
                onOpenSession = { id -> navController.navigate(Screen.SessionDetail.create(id)) }
            )
        }

        composable(
            route = Screen.SessionDetail.route,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { entry ->
            SessionDetailScreen(
                appVm = appVm,
                sessionID = entry.arguments?.getString("sessionId").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Progress.route) {
            ProgressScreen(
                appVm = appVm,
                onOpenExport = { navController.navigate(Screen.Export.route) }
            )
        }

        composable(Screen.Body.route) {
            BodyScreen(appVm = appVm)
        }

        composable(Screen.Run.route) {
            RunScreen(appVm = appVm, onBack = { navController.popBackStack() })
        }

        composable(Screen.Plans.route) {
            PlansScreen(
                appVm = appVm,
                onBack = { navController.popBackStack() },
                onOpenImport = { navController.navigate(Screen.ImportPlan.route) },
                onOpenPlan = { planId -> navController.navigate(Screen.PlanBuilder.create(planId)) }
            )
        }

        composable(
            route = Screen.PlanBuilder.route,
            arguments = listOf(navArgument("planId") { type = NavType.StringType })
        ) { entry ->
            PlanBuilderScreen(
                appVm = appVm,
                planID = entry.arguments?.getString("planId").orEmpty(),
                onBack = { navController.popBackStack() },
                onOpenDay = { planId, dayId -> navController.navigate(Screen.DayEditor.create(planId, dayId)) }
            )
        }

        composable(
            route = Screen.DayEditor.route,
            arguments = listOf(
                navArgument("planId") { type = NavType.StringType },
                navArgument("dayId") { type = NavType.StringType }
            )
        ) { entry ->
            DayEditorScreen(
                appVm = appVm,
                planID = entry.arguments?.getString("planId").orEmpty(),
                dayID = entry.arguments?.getString("dayId").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ImportPlan.route) {
            ImportPlanScreen(appVm = appVm, onBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                appVm = appVm,
                onBack = { navController.popBackStack() },
                onOpenExport = { navController.navigate(Screen.Export.route) }
            )
        }

        composable(Screen.Export.route) {
            ExportScreen(appVm = appVm, onBack = { navController.popBackStack() })
        }
    }
}
