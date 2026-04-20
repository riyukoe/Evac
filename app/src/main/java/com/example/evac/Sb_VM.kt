package com.example.evac

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import com.example.evac.SupabaseClientProvider.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email


// Sb_VM.kt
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
}