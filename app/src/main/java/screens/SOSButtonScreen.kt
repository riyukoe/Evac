package screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.core.content.ContextCompat
import com.example.evac.Sb_VM
import com.google.android.gms.location.LocationServices
import android.content.Intent
import android.net.Uri

import kotlinx.serialization.Serializable
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SOSButtonScreen(vm: Sb_VM) {
    val context = LocalContext.current

    var status by remember { mutableStateOf("Ready when you are") }
    var loading by remember { mutableStateOf(false) }

    val fusedClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun successMessage(): String = "SOS recorded"
    fun failMessage(): String = "SOS failed"

    fun openSmsComposer(emergencyPhone: String, smsBody: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$emergencyPhone")
            putExtra("sms_body", smsBody)
        }
        context.startActivity(intent)
    }

    val appName = "Evac SOS"

    fun getSenderName(onResult: (String) -> Unit) {
        vm.getCurrentUserData { res ->
            val user = res.getOrNull()
            val name = buildString {
                if (!user?.firstName.isNullOrBlank()) append(user?.firstName)
                if (!user?.lastName.isNullOrBlank()) {
                    if (isNotEmpty()) append(" ")
                    append(user?.lastName)
                }
            }.ifBlank { "Unknown sender" }

            onResult(name)
        }
    }

    fun mapsLink(lat: Double?, lon: Double?): String? {
        if (lat == null || lon == null) return null
        // GMAPS LINK
        return "https://www.google.com/maps?q=$lat,$lon"
    }

    fun buildSmsBody(
        senderName: String,
        lat: Double?,
        lon: Double?
    ): String {
        val link = mapsLink(lat, lon)

        return buildString {
            append("Evac SOS emergency alert (automated)\n")
            append("From: $senderName\n\n")
            append("I need help!\n")

            if (lat != null && lon != null) {
                append("Location: $lat, $lon\n")
                append("Map: $link\n")
            } else {
                append("Location: unavailable\n")
            }

            append("\nPlease call/text me immediately.")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("SOS") })
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Tap the SOS button to send an emergency request to your emergency contact. We'll try to attach your location when possible.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    enabled = !loading,
                    onClick = {
                        loading = true
                        status = "Checking location…"

                        if (!hasFineLocationPermission()) {
                            status = "Sending SOS…"
                            vm.recordSosEvent(
                                latitude = null,
                                longitude = null,
                                accuracyM = null,
                                onResult = { result ->
                                    if (result.isSuccess) {
                                        status = successMessage()

                                        vm.getEmergencyContact { contactResult ->
                                            val contact = contactResult.getOrNull()
                                            val phone = contact?.contact_phone

                                            if (!phone.isNullOrBlank()) {
                                                getSenderName { senderName ->
                                                    val smsBody = buildSmsBody(
                                                        senderName = senderName,
                                                        lat = null,
                                                        lon = null
                                                    )
                                                    openSmsComposer(phone, smsBody)
                                                    loading = false
                                                }
                                            } else {
                                                loading = false
                                            }
                                        }
                                    } else {
                                        status = failMessage()
                                        loading = false
                                    }
                                }
                            )
                            return@Button
                        }

                        fusedClient.lastLocation
                            .addOnSuccessListener { loc ->
                                status = "Sending SOS…"
                                vm.recordSosEvent(
                                    latitude = loc?.latitude,
                                    longitude = loc?.longitude,
                                    accuracyM = loc?.accuracy?.toDouble(),
                                    onResult = { result ->
                                        if (result.isSuccess) {
                                            status = successMessage()

                                            val lat = loc?.latitude
                                            val lon = loc?.longitude

                                            vm.getEmergencyContact { contactResult ->
                                                val contact = contactResult.getOrNull()
                                                val phone = contact?.contact_phone

                                                if (!phone.isNullOrBlank()) {
                                                    getSenderName { senderName ->
                                                        val smsBody = buildSmsBody(
                                                            senderName = senderName,
                                                            lat = lat,
                                                            lon = lon
                                                        )
                                                        openSmsComposer(phone, smsBody)
                                                        loading = false
                                                    }
                                                } else {
                                                    loading = false
                                                }
                                            }
                                        } else {
                                            status = failMessage()
                                            loading = false
                                        }
                                    }
                                )
                            }
                            .addOnFailureListener {
                                status = "Location unavailable. Sending SOS…"
                                vm.recordSosEvent(
                                    latitude = null,
                                    longitude = null,
                                    accuracyM = null,
                                    onResult = { result ->
                                        if (result.isSuccess) {
                                            status = successMessage()

                                            vm.getEmergencyContact { contactResult ->
                                                val contact = contactResult.getOrNull()
                                                val phone = contact?.contact_phone

                                                if (!phone.isNullOrBlank()) {
                                                    getSenderName { senderName ->
                                                        val smsBody = buildSmsBody(
                                                            senderName = senderName,
                                                            lat = null,
                                                            lon = null
                                                        )
                                                        openSmsComposer(phone, smsBody)
                                                        loading = false
                                                    }
                                                } else {
                                                    loading = false
                                                }
                                            }
                                        } else {
                                            status = failMessage()
                                            loading = false
                                        }
                                    }
                                )
                            }
                    },
                    modifier = Modifier.size(300.dp),
                    shape = CircleShape
                ) {
                    Text(
                        text = if (loading) "Sending…" else "SOS",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (status.contains("failed", ignoreCase = true))
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}