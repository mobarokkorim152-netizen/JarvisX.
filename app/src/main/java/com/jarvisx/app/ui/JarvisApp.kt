package com.jarvisx.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jarvisx.app.ui.screens.ChatScreen
import com.jarvisx.app.ui.screens.CodingLabScreen
import com.jarvisx.app.ui.screens.DashboardScreen
import com.jarvisx.app.ui.screens.SettingsScreen
import com.jarvisx.app.ui.screens.VoiceScreen

private data class Tab(val route: String, val icon: String, val label: String)

private val tabs = listOf(
    Tab("home", "🏠", "Home"),
    Tab("chat", "💬", "Chat"),
    Tab("voice", "🎙", "Voice"),
    Tab("code", "💻", "Code"),
    Tab("settings", "⚙️", "Settings")
)

@Composable
fun JarvisApp(vm: MainViewModel = viewModel()) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    fun go(r: String) {
        nav.navigate(r) {
            popUpTo(nav.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Panel) {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = route == t.route,
                        onClick = { go(t.route) },
                        icon = { Text(t.icon, fontSize = 20.sp) },
                        label = { Text(t.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = Cyan,
                            unselectedTextColor = TextDim,
                            indicatorColor = Color(0xFF12304A)
                        )
                    )
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") { DashboardScreen(vm, onGo = { go(it) }) }
            composable("chat") { ChatScreen(vm) }
            composable("voice") { VoiceScreen(vm) }
            composable("code") { CodingLabScreen(vm) }
            composable("settings") { SettingsScreen(vm) }
        }
    }
}
