package com.example.evac

import kotlinx.serialization.Serializable

@Serializable
data class UserAccount(
    val firstName: String,
    val lastName: String,
    val contactNumber: String,
)
