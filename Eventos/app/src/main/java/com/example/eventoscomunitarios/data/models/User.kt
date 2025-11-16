package com.example.eventoscomunitarios.data.models

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("uid") val uid: String,
    @SerializedName("email") val email: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("photoURL") val photoURL: String?,
    @SerializedName("bio") val bio: String?,
    @SerializedName("isOrganizer") val isOrganizer: Boolean,
    @SerializedName("eventsAttended") val eventsAttended: Int,
    @SerializedName("eventsCreated") val eventsCreated: Int,
    @SerializedName("authProvider") val authProvider: String
)

data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("user") val user: User?,
    @SerializedName("isNewUser") val isNewUser: Boolean? = null,
    @SerializedName("error") val error: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val displayName: String
)

data class GoogleAuthRequest(
    val idToken: String
)

data class FacebookAuthRequest(
    val idToken: String
)