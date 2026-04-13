package com.example.evac

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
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
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.input.KeyboardType
import navigation.MainScreen
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import screens.AccountScreen
import screens.EditProfileScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evac.SupabaseClientProvider.supabase
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest


object SupabaseClientProvider {
    val supabase = createSupabaseClient(
        supabaseUrl = "https://jojugrrumxyiocuusgem.supabase.co",
        supabaseKey = "sb_publishable_mCggILGr_yw9-Le2CrR_9w_VDgR14YH"
    ) {
        install(Auth){
            autoLoadFromStorage = true
            alwaysAutoRefresh = true
        }
        install(Postgrest)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            EvacTheme {

                val navController = rememberNavController()

                // State to track if dialog should be shown
                var showErrorDialog by remember { mutableStateOf(false) }

                // Show the dialog if state is true
                if (showErrorDialog) {
                    alertDialog(onDismiss = { showErrorDialog = false })
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(navController = navController,
                            startDestination = "Splash",
                            modifier = Modifier.padding(innerPadding)) {

                        //Checks first if a user is logged in
                        composable("Splash") {
                            LaunchedEffect(Unit) {

                                val deadlineMs = System.currentTimeMillis() + 3500L // up to 3.5s
                                var SessVal : Boolean = false

                                while (System.currentTimeMillis() < deadlineMs) {
                                    val session = supabase.auth.currentSessionOrNull()

                                    if (session != null) {
                                        SessVal = true
                                    }
                                    else {
                                        SessVal = false
                                    }


                                }
                                Log.d("Session", "session is $SessVal")

                                if (SessVal == true) {
                                    Log.d("Session", "session is true")
                                    navController.navigate("main") {
                                        popUpTo("splash") {
                                            inclusive = true
                                        }
                                    }
                                }
                                else
                                {
                                    Log.d("Session", "session is false")
                                    navController.navigate("getStarted") {
                                        popUpTo("splash") {
                                            inclusive = true
                                        }
                                    }
                                }
                            }
                        }

                        //Defines route to Get started screen
                        composable("getStarted") {
                            GetStartedScreen(
                                onGetStartedClick = {
                                    navController.navigate("login")
                                }
                            )
                        }

                        //Defines route to sign up screen
                        composable("signup") {
                            val viewModel: Sb_VM = androidx.lifecycle.viewmodel.compose.viewModel()
                            SignUpScreen(
                                onBackClick = { navController.popBackStack() },
                                onCreateAccountClick = {
                                    user, email, password ->
                                    viewModel.createAccount(user = user,
                                                            email,
                                                            password) {
                                        result ->
                                        result.fold(onSuccess = {navController.navigate("login")
                                            },
                                            onFailure = { e ->// show error UI / log it instead of navigating
                                                Log.e("Signup", "Insert failed", e)
                                            })
                                    }
                                }
                            )
                        }

                        //Defines route to login screen
                        composable("login") {
                            val viewModel: Sb_VM = androidx.lifecycle.viewmodel.compose.viewModel()
                            LoginScreen(onBackClick = { navController.popBackStack() },
                                        onLoginClick = { //{TODO Change to Supabase login}
                                            email, password ->
                                            viewModel.checkUser(email,
                                                                password){
                                                result ->
                                                result.fold(onSuccess = {
                                                    navController.navigate("main"
                                                    )},
                                                    onFailure = { e ->// show error UI / log it instead of navigating
                                                        Log.e("Signup", "Insert failed", e)})
                                            }
                                        },
                                        onSignInClick = { navController.navigate("signup")})
                        }
                        // Defines route to main screen
                        composable("main") {
                            MainScreen()
                        }

                        composable("account") {
                            AccountScreen(navController)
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
    )    {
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
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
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
fun LoginScreen(modifier: Modifier = Modifier, onBackClick: () -> Unit = {}, onLoginClick: (email:String , password: String ) -> Unit, onSignInClick : () -> Unit = {}) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center)
    {

        Text(text = "Let’s Get You Safe.", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder  = { Text("example@example.com")},
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(24.dp))

        var passwordVisible by rememberSaveable { mutableStateOf(false) }
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder  = { Text("Password")},
            label = { Text("Password") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible)
                    Icons.Filled.Visibility
                else Icons.Filled.VisibilityOff
                val description = if (passwordVisible) "Hide password" else "Show password"

                IconButton(onClick = {passwordVisible = !passwordVisible}){
                    Icon(imageVector  = image, description)
                }
            }
        )

        TextButton(
            onClick = onSignInClick
        ) {
            Text(
                text = "Don't have an account yet? Sign Up",
                textDecoration = TextDecoration.Underline
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = { onLoginClick(email, password) }, Modifier.width(150.dp)) {
            Text("Sign In")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onBackClick, Modifier.width(150.dp)) {
            Text("Go Back")
        }

    }
}

@Composable
fun SignUpScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onCreateAccountClick: (context: UserAccount, email: String, password: String) -> Unit)
{

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 50.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    )
    {

        Text(
            text = "Create Your Account",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "This helps us provide faster emergency assistance.",
            modifier = Modifier.padding(bottom = 35.dp),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("First Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Last Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = contactNumber,
            onValueChange = { contactNumber = it },
            label = { Text("Contact Number") },
            placeholder = { Text("+63 9XX XXX XXXX") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        var passwordVisible by rememberSaveable { mutableStateOf(false) }
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible)
                    Icons.Filled.Visibility
                else Icons.Filled.VisibilityOff
                val description = if (passwordVisible) "Hide password" else "Show password"

                IconButton(onClick = {passwordVisible = !passwordVisible}){
                    Icon(imageVector  = image, description)
                }
            }
        )

        Spacer(modifier = Modifier.height(32.dp))


        Button(
            onClick = {
                val newUser = UserAccount(firstName, lastName, contactNumber)
                onCreateAccountClick(newUser, email, password) // Pass the "tuple" object here
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Create Account")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onBackClick) {
            Text("Back to Login")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    EvacTheme {
        LoginScreen(
            onBackClick = {},
            onLoginClick = { _, _ -> },
            onSignInClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpScreenPreview() {
    EvacTheme {
        SignUpScreen(onCreateAccountClick = { _, _, _ -> })
    }
}

@Composable
fun alertDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,title = { Text(text = "Login Failed") },
        text = { Text(text = "The email or password you entered is incorrect. Please try again.") },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}


