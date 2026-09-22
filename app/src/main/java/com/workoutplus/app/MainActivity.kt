package com.workoutplus.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.workoutplus.app.data.engine.WorkoutSnapshot
import com.workoutplus.app.domain.i18n.localName
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.Dates
import com.workoutplus.app.ui.components.LocalImageCache
import com.workoutplus.app.ui.navigation.NavGraph
import com.workoutplus.app.ui.navigation.Screen
import com.workoutplus.app.ui.theme.WorkoutPlusTheme
import dagger.hilt.android.AndroidEntryPoint

data class BottomNavItem(val labelRes: Int, val icon: ImageVector, val route: String)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkoutPlusTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val appVm: AppViewModel = hiltViewModel()
    val context = LocalContext.current
    val navController = rememberNavController()

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        appVm.syncRestAlertsFromSettings()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var pending by remember { mutableStateOf<WorkoutSnapshot?>(null) }
    LaunchedEffect(Unit) {
        if (!appVm.engineState.value.isActive) {
            pending = appVm.pendingSnapshot()
        }
    }

    CompositionLocalProvider(LocalImageCache provides appVm.imageCache) {
        MainScaffold(navController = navController, appVm = appVm)
    }

    pending?.let { snap ->
        AlertDialog(
            onDismissRequest = { },
            title = { Text(stringResource(R.string.unfinished_workout)) },
            text = {
                Text(
                    stringResource(
                        R.string.unfinished_message,
                        snap.workout.localName(),
                        Dates.dateTimeShort(snap.startDate),
                        snap.logged.size
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    appVm.resumeSnapshot(appVm.activePlanID.value, snap)
                    pending = null
                }) { Text(stringResource(R.string.resume)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    appVm.clearSnapshot()
                    pending = null
                }) { Text(stringResource(R.string.discard)) }
            }
        )
    }
}

@Composable
private fun MainScaffold(navController: NavHostController, appVm: AppViewModel) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        BottomNavItem(R.string.tab_workouts, Icons.Filled.FitnessCenter, Screen.Home.route),
        BottomNavItem(R.string.tab_exercises, Icons.AutoMirrored.Filled.List, Screen.Library.route),
        BottomNavItem(R.string.tab_history, Icons.Filled.History, Screen.History.route),
        BottomNavItem(R.string.tab_progress, Icons.Filled.Timeline, Screen.Progress.route),
        BottomNavItem(R.string.tab_body, Icons.Filled.Person, Screen.Body.route),
    )
    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.route == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            icon = { Icon(item.icon, contentDescription = stringResource(item.labelRes)) },
                            label = { Text(stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavGraph(
            navController = navController,
            appVm = appVm,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}
