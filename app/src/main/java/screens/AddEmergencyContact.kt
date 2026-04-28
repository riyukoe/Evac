package screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.widget.Toast
import android.content.Context
import com.example.evac.Sb_VM
import com.example.evac.EmergencyContact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEmergencyContactScreen(
    onBackClick: () -> Unit = {}
) {
    val vm: Sb_VM = viewModel()
    val context = androidx.compose.ui.platform.LocalContext.current

    var contactName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }

    var existingContact by remember { mutableStateOf<com.example.evac.EmergencyContact?>(null) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        loading = true
        vm.getEmergencyContact { refreshResult ->
            loading = false

            if (refreshResult.isSuccess) {
                val updated = refreshResult.getOrNull()
                existingContact = updated
                contactPhone = updated?.contact_phone.orEmpty()
                contactName = updated?.contact_name.orEmpty()
            } else {
                Toast.makeText(
                    context,
                    refreshResult.exceptionOrNull()?.message ?: "Failed to load contact",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existingContact == null) "Emergency Contact" else "Manage Contact") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = if (loading) "Loading..." else if (existingContact == null) "Add Emergency Contact" else "Your Saved Contact",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (loading) {
                Text("Please wait…")
                return@Column
            }

            // If saved, show a quick summary + delete button
            if (existingContact != null) {
                Text("Saved phone: ${existingContact?.contact_phone}")
                if (!existingContact?.contact_name.isNullOrBlank()) {
                    Text("Saved name: ${existingContact?.contact_name}")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        vm.deleteEmergencyContact { result ->
                            if (result.isSuccess) {
                                Toast.makeText(context, "Emergency contact removed", Toast.LENGTH_SHORT).show()
                                existingContact = null
                                contactPhone = ""
                                contactName = ""
                            } else {
                                val msg = result.exceptionOrNull()?.message ?: "Failed to remove contact"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Remove Contact")
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            OutlinedTextField(
                value = contactName,
                onValueChange = { contactName = it },
                label = { Text("Contact Name (optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = contactPhone,
                onValueChange = { contactPhone = it },
                label = { Text("Contact Phone") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val phone = contactPhone.trim()
                    val name = contactName.trim().ifBlank { null }

                    if (phone.isBlank()) {
                        Toast.makeText(context, "Phone number is required", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    saving = true
                    vm.upsertEmergencyContact(
                        contactPhone = phone,
                        contactName = name
                    ) { result ->
                        saving = false
                        if (result.isSuccess) {
                            Toast.makeText(context, "Emergency contact saved!", Toast.LENGTH_SHORT).show()
                            // refresh saved state
                            vm.getEmergencyContact { refreshResult ->
                                val updated = refreshResult.getOrNull()
                                existingContact = updated
                                contactPhone = updated?.contact_phone.orEmpty()
                                contactName = updated?.contact_name.orEmpty()
                            }
                        } else {
                            val msg = result.exceptionOrNull()?.message ?: "Failed to save contact"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = !saving
            ) {
                Text(if (existingContact == null) "Save Changes" else "Update Contact")
            }
        }
    }
}