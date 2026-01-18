package com.example.evac

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.evac.ui.theme.EvacTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EvacTheme {

                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    NavHost(navController = navController,
                            startDestination = "getStarted",
                            modifier = Modifier.padding(innerPadding)) {

                        //Defines route to Get started screen
                        composable("getStarted") {
                            GetStartedScreen(
                                onGetStartedClick = {
                                    navController.navigate("login")
                                }
                            )
                        }

                        //Defines route to login screen
                        composable("login") {
                            LoginScreen(onBackClick = { navController.popBackStack() },
                                        onLoginClick = {},
                                        onSignInClick = {})
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun GetStartedScreen(modifier: Modifier = Modifier, onGetStartedClick: () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Placeholder for an Illustration/Logo
        // Replace 'R.drawable.ic_launcher_foreground' with official logo
        Icon(
            painter = painterResource(id = android.R.drawable.ic_menu_directions),
            contentDescription = "App Logo",
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Evac Locator",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Your safety is our priority. Get real-time evacuation routes and emergency updates tailored to your location.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Pushes the button to the bottom
        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onGetStartedClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Get Started",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GetStartedPreview() {
    EvacTheme {
        GetStartedScreen(onGetStartedClick = {})
    }
}

@Composable
fun LoginScreen(modifier: Modifier = Modifier, onBackClick: () -> Unit = {}, onLoginClick: () -> Unit = {},  onSignInClick : () -> Unit = {}) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center)
    {

        Text(text = "Login Screen", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder  = { Text("example@example.com")},
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder  = { Text("Password")},
            label = { Text("Password") }
        )

        TextButton(
            onClick = onSignInClick
        ) {
            Text("Sign Up")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onLoginClick, Modifier.width(150.dp)) {
            Text("Sign In")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onBackClick, Modifier.width(150.dp)) {
            Text("Go Back")
        }

    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    EvacTheme {
        LoginScreen()
    }
}


//Nav Bar UI
//@Composable
//fun NavigationBarExample(modifier: Modifier = Modifier) {
//    val navController = rememberNavController()
//    val startDestination = Destination.SONGS
//    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }
//
//    Scaffold(
//        modifier = modifier,
//        bottomBar = {
//            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
//                Destination.entries.forEachIndexed { index, destination ->
//                    NavigationBarItem(
//                        selected = selectedDestination == index,
//                        onClick = {
//                            navController.navigate(route = destination.route)
//                            selectedDestination = index
//                        },
//                        icon = {
//                            Icon(
//                                destination.icon,
//                                contentDescription = destination.contentDescription
//                            )
//                        },
//                        label = { Text(destination.label) }
//                    )
//                }
//            }
//        }
//    ) { contentPadding ->
//        AppNavHost(navController, startDestination, modifier = Modifier.padding(contentPadding))
//    }
//}
//
//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun NavigationBarExample() {
//    EvacTheme {
//        GetStartedScreen(onGetStartedClick = {})
//    }
//}
