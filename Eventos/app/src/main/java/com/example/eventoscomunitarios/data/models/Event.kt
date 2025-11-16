package com.example.eventoscomunitarios.data.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Event(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("date") val date: String,
    @SerializedName("time") val time: String,
    @SerializedName("location") val location: String,
    @SerializedName("category") val category: String,
    @SerializedName("maxAttendees") val maxAttendees: Int?,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("organizerId") val organizerId: String,
    @SerializedName("organizerName") val organizerName: String,
    @SerializedName("organizerPhoto") val organizerPhoto: String?,
    @SerializedName("attendeesCount") val attendeesCount: Int,
    @SerializedName("averageRating") val averageRating: Float,
    @SerializedName("ratingsCount") val ratingsCount: Int,
    @SerializedName("status") val status: String
) : Parcelable

data class EventsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("count") val count: Int,
    @SerializedName("events") val events: List<Event>
)

data class EventResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("event") val event: Event
)

data class CreateEventRequest(
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val category: String,
    val maxAttendees: Int?,
    val imageUrl: String?
)