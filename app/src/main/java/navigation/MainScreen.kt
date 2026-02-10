package navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

@Composable
fun MainScreen() {
    // To track which screen is displayed
    val navController = rememberNavController()

    // Pulls items from BottomNavItem.kt
    val items = listOf(
        BottomNavItem.Map,
        BottomNavItem.Emergency,
        BottomNavItem.News,
        BottomNavItem.Account
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentRoute by navController.currentBackStackEntryAsState()
                val route = currentRoute?.destination?.route

                items.forEach { item ->
                    NavigationBarItem(
                        selected = route == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        // To manage screen swapping
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Map.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(BottomNavItem.Map.route) { PlaceholderScreen("Map goes here") }
            composable(BottomNavItem.Emergency.route) { PlaceholderScreen("Emergency button goes here") }
            composable(BottomNavItem.News.route) { PlaceholderScreen("News screen goes here") }
            composable(BottomNavItem.Account.route) { PlaceholderScreen("Account details go here") }
        }
    }
}

@Composable
fun PlaceholderScreen(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text)
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    // Fake NavController for preview purposes
    val fakeNavController = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf(
                    BottomNavItem.Map,
                    BottomNavItem.Emergency,
                    BottomNavItem.News,
                    BottomNavItem.Account
                ).forEach { item ->
                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { _ ->
        PlaceholderScreen("Preview: Main Screen")
    }
}
