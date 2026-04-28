package com.example.evac

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evac.UserAccount
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import com.example.evac.SupabaseClientProvider.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.postgrest.query.PostgrestQueryBuilder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.coroutines.delay


// Sb_VM.kt
import kotlinx.serialization.Serializable

@Serializable
data class SosEventInsert(
    val user_id: String,
    val user_display_name: String,
    val latitude: Double?,
    val longitude: Double?,
    val accuracy_m: Double?,
    val sent_message: String,
    val status: String,
    val error_message: String?
)
@Serializable
data class EmergencyContact(
    val user_id: String,
    val contact_phone: String,
    val contact_name: String? = null
)

class Sb_VM : ViewModel() {

    fun createAccount(
        user: UserAccount,
        email: String,
        pass: String,
        onResult: (Result<Unit>) -> Unit
        ) {
        // Signs up user to auth api in supabase
        // creates unique id which is referenced in profiles table where user data is stored
            viewModelScope.launch {
            try {

                val SignupResult = supabase.auth.signUpWith(Email) {
                    this.email = email
                    this.password =  pass
                }

                val authUserId = run {

                    var id: String? = null
                    val deadlineMs = System.currentTimeMillis() + 3000L // up to 5s

                while (System.currentTimeMillis() < deadlineMs && id == null) {
                    id = supabase.auth.currentUserOrNull()?.id
                    if (id == null) {
                        kotlinx.coroutines.delay(200L)
                    }
                }
                id ?:
                throw
                IllegalStateException(
                    "Auth session not available after sign up. Try again / check login config."
                )
            }

                supabase
                    .from("profiles")
                    .insert(
                        mapOf(
                            "id" to authUserId,
                        "firstname" to user.firstName,
                        "lastname" to user.lastName,
                        "phnum" to user.contactNumber))
                onResult(Result.success(Unit))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun checkUser(email: String, password : String, onResult: (Result<Unit>) -> Unit){

        viewModelScope.launch {
            try {
                supabase.auth.signInWith(Email) {
                    this.email = email.trim()
                    this.password = password
                }
                onResult(Result.success(Unit))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun getCurrentUserData(onResult: (Result<UserAccount>) -> Unit) {
        viewModelScope.launch {
            try {
                val user = supabase.auth.currentUserOrNull()
                    ?: throw Exception("User not logged in")

                val profile = supabase
                    .from("profiles")
                    .select {
                        filter { eq("id", user.id) }
                    }
                    .decodeSingle<UserAccount>()

                val email = user.email ?: ""

                onResult(Result.success(profile.copy(email = email)))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun updateUserData(
        user: UserAccount,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val userId = supabase.auth.currentUserOrNull()?.id
                    ?: throw Exception("User not logged in")

                supabase
                    .from("profiles")
                    .update(
                        mapOf(
                            "firstname" to user.firstName,
                            "lastname" to user.lastName,
                            "phnum" to user.contactNumber
                        )
                    ) {
                        filter {
                            eq("id", userId)
                        }
                    }

                onResult(Result.success(Unit))

            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun updateAuthData(
        email: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                supabase.auth.updateUser {
                    if (email.isNotBlank()) this.email = email
                    if (password.isNotBlank()) this.password = password
                }

                onResult(Result.success(Unit))

            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun logout(onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            try {
                supabase.auth.signOut()
                onResult(Result.success(Unit))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    private val _centers = MutableStateFlow<List<EvacuationCenter>>(emptyList())
    // Variable to be accessed by other files
    val centers = _centers.asStateFlow()

    fun loadNearestCenters (lat: Double, lng: Double)
    {
        viewModelScope.launch {
            try
            {
                val result = supabase.postgrest.rpc(
                    function = "get_nearest_evacuation_center",
                    parameters = buildJsonObject {
                        put("p_lat", lat)
                        put("p_lng", lng)
                    }
                )
                val decoded = result.decodeList<EvacuationCenter>()
                _centers.value = decoded
            }
            catch (e: Exception) {
                Log.e("Centers", "Failed to load centers", e)
                _centers.value = emptyList()
            }
        }
    }

    fun upsertEmergencyContact(
        contactPhone: String,
        contactName: String?,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val userId = supabase.auth.currentUserOrNull()?.id
                    ?: throw Exception("User not logged in")

                val row = buildJsonObject {
                    put("user_id", userId)
                    put("contact_phone", contactPhone)
                    if (contactName != null) put("contact_name", contactName)
                }

                val payload: JsonArray = JsonArray(listOf(row))

                supabase
                    .from("emergency_contacts")
                    .upsert(payload)

                onResult(Result.success(Unit))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun recordSosEvent(
        latitude: Double?,
        longitude: Double?,
        accuracyM: Double?,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val user = supabase.auth.currentUserOrNull()
                    ?: throw Exception("User not logged in")

                val payload = SosEventInsert(
                    user_id = user.id,
                    user_display_name = user.userMetadata?.get("full_name")?.toString() ?: "",
                    latitude = latitude,
                    longitude = longitude,
                    accuracy_m = accuracyM,
                    sent_message = "I need help!",
                    status = "queued",
                    error_message = null
                )

                supabase
                    .from("sos_events")
                    .insert(payload)

                onResult(Result.success(Unit))
            } catch (e: Exception) {
                android.util.Log.e("SOS_INSERT", "Insert failed", e)
                onResult(Result.failure(e))
            }
        }
    }

    fun getEmergencyContact(
        onResult: (Result<EmergencyContact?>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val userId = supabase.auth.currentUserOrNull()?.id
                    ?: throw Exception("User not logged in")

                // Since user_id is the PK, at most 1 row exists
                val result = supabase
                    .from("emergency_contacts")
                    .select { filter { eq("user_id", userId) } }
                    .decodeList<EmergencyContact>()

                onResult(Result.success(result.firstOrNull()))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun deleteEmergencyContact(
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val userId = supabase.auth.currentUserOrNull()?.id
                    ?: throw Exception("User not logged in")

                supabase
                    .from("emergency_contacts")
                    .delete {
                        filter { eq("user_id", userId) }
                    }

                onResult(Result.success(Unit))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

}