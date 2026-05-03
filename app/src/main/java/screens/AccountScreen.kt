package screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.evac.Sb_VM
import com.example.evac.UserAccount
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    navController: NavController,
    onLogoutSuccess: () -> Unit
) {

    val viewModel: Sb_VM = viewModel()

    // User Info
    var user by remember { mutableStateOf<UserAccount?>(null) }
    var loadingUser by remember { mutableStateOf(true) }

    // ✅ Load logged-in user's personal information
    LaunchedEffect(Unit) {
        viewModel.getCurrentUserData { result ->
            result.onSuccess { loadedUser ->
                user = loadedUser
                loadingUser = false
            }
            result.onFailure {
                loadingUser = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account") }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {

            // User Info
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = if (loadingUser) {
                                "Hi,"
                            } else {
                                val first = user?.firstName?.trim().orEmpty()
                                if (first.isNotEmpty()) "Hi, $first" else "Hi,"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = if (loadingUser) "Loading…" else (user?.contactNumber ?: "—"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = if (loadingUser) "Loading…" else (user?.email ?: "—"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

            Spacer(modifier = Modifier.height(16.dp))

            // Menu
            Text(
                text = "Menu",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Menu
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                AccountItemCard(
                    icon = Icons.Default.Person,
                    title = "Personal Information",
                    onClick = {
                        viewModel.getCurrentUserData { result ->
                            result.onSuccess { user ->
                                val json = Json.encodeToString(user)

                                navController.currentBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("user_json", json)

                                navController.navigate("edit_profile")
                            }

                            result.onFailure { e ->
                                Toast.makeText(
                                    navController.context,
                                    "Failed to load profile: ${e::class.java.simpleName} - ${e.message ?: "no message"} - ${e}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                )

                AccountItemCard(
                    icon = Icons.Default.Person,
                    title = "Manage Emergency Contact",
                    onClick = { navController.navigate("add_emergency_contact") }
                )

                AccountItemCard(
                    icon = Icons.Default.Settings,
                    title = "About EvacQ"
                )

                AccountItemCard(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Log out",
                    onClick = {
                        viewModel.logout { result ->
                            result.onSuccess {
                                onLogoutSuccess()
                            }
                            result.onFailure { e ->
                                Toast.makeText(
                                    navController.context,
                                    "Logout failed: ${e.message ?: "Unknown error"}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "v 0.0.1",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun AccountItemCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = icon,
                contentDescription = title
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Go"
            )
        }
    }
}