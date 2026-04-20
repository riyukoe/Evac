package navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.unit.dp
import com.example.evac.UserAccount
import screens.AccountScreen
import screens.EditProfileScreen
import screens.MapScreen
import screens.NewsScreen
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Composable
fun MainScreen(onLogoutSuccess: () -> Unit) {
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
            NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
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
            composable(BottomNavItem.Map.route) { MapScreen()  }
            composable(BottomNavItem.Emergency.route) { PlaceholderScreen("Emergency button goes here") }
            composable(BottomNavItem.News.route) { NewsScreen() }
            composable(BottomNavItem.Account.route) {
                AccountScreen(navController, onLogoutSuccess = onLogoutSuccess)
            }

            composable("edit_profile") {
                val backStackEntry = navController.previousBackStackEntry
                val userJson = backStackEntry
                    ?.savedStateHandle
                    ?.get<String>("user_json")

                if (userJson != null) {
                    val user = Json.decodeFromString<UserAccount>(userJson)
                    EditProfileScreen(
                        user = user,
                        onBackClick = { navController.popBackStack() }
                    )
                } else {
                    Text("Loading profile...")
                }
            }
        }
    }
}

@Composable
fun GMaps(modifier: Modifier = Modifier) {
    val gmaps = MapsActivity()

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){

        gmaps.onCreate(null)

    }
}

@Composable
fun PlaceholderScreen(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        GMaps()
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
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
        {
            PlaceholderScreen("Preview: Main Screen")
        }
    }
}
