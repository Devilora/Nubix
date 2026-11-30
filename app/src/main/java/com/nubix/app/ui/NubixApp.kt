package com.nubix.app.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.nubix.app.FileItem
import com.nubix.app.NubixViewModel

private val tabs = listOf(NavTab("home", "Home", Icons.Outlined.Home), NavTab("files", "Files", Icons.Outlined.Folder),
    NavTab("cloud", "Cloud", Icons.Outlined.Cloud), NavTab("tools", "Tools", Icons.Outlined.Build), NavTab("settings", "Settings", Icons.Outlined.Settings))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NubixApp(vm: NubixViewModel) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    var details by remember { mutableStateOf<FileItem?>(null) }
    var preview by remember { mutableStateOf<FileItem?>(null) }
    var info by remember { mutableStateOf<Pair<String, String>?>(null) }
    fun go(r: String) = nav.navigate(r) { popUpTo(nav.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true }
    fun open(f: FileItem) { preview = f; nav.navigate("preview") }

    Scaffold(containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { if (route in tabs.map { it.route }) CustomBottomNavigation(tabs, route, ::go) }) { pad ->
        NavHost(nav, "splash", Modifier.background(MaterialTheme.colorScheme.background).padding(bottom = pad.calculateBottomPadding()),
            enterTransition = { fadeIn() + slideInHorizontally { it / 12 } }, exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() }, popExitTransition = { fadeOut() + slideOutHorizontally { it / 12 } }) {
            composable("splash") { SplashScreen { nav.navigate("home") { popUpTo("splash") { inclusive = true } } } }
            composable("home") { HomeScreen(vm, ::open, { vm.setCategory(""); go("files") }, { details = it }, { action -> if (action == "Upload to Cloud") go("cloud") else info = action to "This action is part of the UI foundation. No files have been changed." }, { category -> vm.setCategory(category); go("files") }) }
            composable("files") { FilesScreen(vm, { details = it }, ::open) }
            composable("cloud") { CloudScreen(vm) { t, b -> info = t to b } }
            composable("tools") { ToolsScreen { t, b -> info = t to b } }
            composable("settings") { SettingsScreen(vm) { t, b -> info = t to b } }
            composable("preview") { preview?.let { PreviewScreen(it) { nav.popBackStack() } } }
        }
    }
    details?.let { f -> FileDetailsSheet(f, { details = null }, { details = null; open(f) }) }
    info?.let { (t, b) -> AlertDialog({ info = null }, confirmButton = { TextButton({ info = null }) { Text("OK") } }, title = { Text(t) }, text = { Text(b) }) }
}
