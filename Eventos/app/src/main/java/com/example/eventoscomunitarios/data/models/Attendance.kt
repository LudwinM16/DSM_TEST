package com.example.eventoscomunitarios.data.models

import com.google.gson.annotations.SerializedName

data class Attendance(
    @SerializedName("id") val id: String,
    @SerializedName("eventId") val eventId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("eventTitle") val eventTitle: String,
    @SerializedName("eventDate") val eventDate: String,
    @SerializedName("eventTime") val eventTime: String,
    @SerializedName("status") val status: String
)

data class AttendancesResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("count") val count: Int,
    @SerializedName("attendances") val attendances: List<Attendance>
)