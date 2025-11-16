package com.example.eventoscomunitarios.data.api

import com.example.eventoscomunitarios.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Auth endpoints
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/google")
    suspend fun googleAuth(@Body request: GoogleAuthRequest): Response<AuthResponse>

    @POST("api/auth/facebook")
    suspend fun facebookAuth(@Body request: FacebookAuthRequest): Response<AuthResponse>

    @GET("api/auth/profile")
    suspend fun getProfile(@Header("Authorization") token: String): Response<AuthResponse>

    // Events endpoints
    @GET("api/events")
    suspend fun getEvents(
        @Query("status") status: String? = null,
        @Query("category") category: String? = null,
        @Query("limit") limit: Int = 50
    ): Response<EventsResponse>

    @GET("api/events/{eventId}")
    suspend fun getEventById(@Path("eventId") eventId: String): Response<EventResponse>

    @POST("api/events")
    suspend fun createEvent(
        @Header("Authorization") token: String,
        @Body request: CreateEventRequest
    ): Response<EventResponse>

    @PUT("api/events/{eventId}")
    suspend fun updateEvent(
        @Header("Authorization") token: String,
        @Path("eventId") eventId: String,
        @Body request: CreateEventRequest
    ): Response<AuthResponse>

    @DELETE("api/events/{eventId}")
    suspend fun deleteEvent(
        @Header("Authorization") token: String,
        @Path("eventId") eventId: String
    ): Response<AuthResponse>

    // Attendance endpoints
    @POST("api/events/{eventId}/attend")
    suspend fun attendEvent(
        @Header("Authorization") token: String,
        @Path("eventId") eventId: String
    ): Response<AuthResponse>

    @DELETE("api/events/{eventId}/attend")
    suspend fun cancelAttendance(
        @Header("Authorization") token: String,
        @Path("eventId") eventId: String
    ): Response<AuthResponse>

    @GET("api/my-attendances")
    suspend fun getMyAttendances(
        @Header("Authorization") token: String
    ): Response<AttendancesResponse>

    // Review endpoints
    @GET("api/events/{eventId}/reviews")
    suspend fun getEventReviews(@Path("eventId") eventId: String): Response<ReviewsResponse>

    @POST("api/events/{eventId}/reviews")
    suspend fun createReview(
        @Header("Authorization") token: String,
        @Path("eventId") eventId: String,
        @Body request: CreateReviewRequest
    ): Response<AuthResponse>
}