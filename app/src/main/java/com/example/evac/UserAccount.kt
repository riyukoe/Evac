package com.example.evac

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserAccount(
    @SerialName("firstname") val firstName: String,
    @SerialName("lastname") val lastName: String,
    @SerialName("phnum") val contactNumber: String,
    val email: String = ""
)

@Serializable
data class EvacuationCenter( // Data class when extracting details of Evacuation centers
    val id: Int,
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val distance_meters: Double
)