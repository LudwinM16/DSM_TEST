package com.example.eventoscomunitarios.data.models

import com.google.gson.annotations.SerializedName

data class Review(
    @SerializedName("id") val id: String,
    @SerializedName("eventId") val eventId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("userName") val userName: String,
    @SerializedName("userPhoto") val userPhoto: String?,
    @SerializedName("rating") val rating: Int,
    @SerializedName("comment") val comment: String
)

data class ReviewsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("count") val count: Int,
    @SerializedName("reviews") val reviews: List<Review>
)

data class CreateReviewRequest(
    val rating: Int,
    val comment: String
)