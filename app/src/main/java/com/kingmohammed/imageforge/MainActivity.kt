package com.kingmohammed.imageforge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kingmohammed.imageforge.ui.HomeScreen
import com.kingmohammed.imageforge.ui.LibraryScreen
import com.kingmohammed.imageforge.ui.NeonMagenta
import com.kingmohammed.imageforge.ui.SettingsScreen
import com.kingmohammed.imageforge.ui.Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Theme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
                    val nav = rememberNavController()
                    val backStack by nav.currentBackStackEntryAsState()
                    val route = backStack?.destination?.route

                    fun go(r: String) {
                        nav.navigate(r) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        bottomBar = {
                            NavigationBar(containerColor = Color(0xFF0E0618), tonalElevation = 0.dp) {
                                NavigationBarItem(
                                    selected = route == "home",
                                    onClick = { go("home") },
                                    icon = { Icon(Icons.Default.Home, null) },
                                    label = { Text("الرئيسية") },
                                    colors = navColors()
                                )
                                NavigationBarItem(
                                    selected = route == "library",
                                    onClick = { go("library") },
                                    icon = { Icon(Icons.Default.PhotoLibrary, null) },
                                    label = { Text("المكتبة") },
                                    colors = navColors()
                                )
                                NavigationBarItem(
                                    selected = route == "settings",
                                    onClick = { go("settings") },
                                    icon = { Icon(Icons.Default.Settings, null) },
                                    label = { Text("الإعدادات") },
                                    colors = navColors()
                                )
                            }
                        }
                    ) { inner ->
                        NavHost(
                            navController = nav,
                            startDestination = "home",
                            modifier = Modifier.padding(inner)
                        ) {
                            composable("home") { HomeScreen(nav) }
                            composable("library") { LibraryScreen(nav) }
                            composable("settings") { SettingsScreen(nav) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = NeonMagenta,
    selectedTextColor = NeonMagenta,
    indicatorColor = NeonMagenta.copy(alpha = 0.15f),
    unselectedIconColor = Color(0xFF8A7AA8),
    unselectedTextColor = Color(0xFF8A7AA8)
)
