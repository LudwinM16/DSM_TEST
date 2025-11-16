package com.example.eventoscomunitarios.data.repository

import android.content.Context
import com.example.eventoscomunitarios.data.api.RetrofitClient
import com.example.eventoscomunitarios.data.models.*
import com.example.eventoscomunitarios.utils.PreferencesManager

class EventRepository(private val context: Context) {
    private val api = RetrofitClient.apiService
    private val prefs = PreferencesManager(context)

    suspend fun getEvents(status: String? = null, category: String? = null): Result<List<Event>> {
        return try {
            val response = api.getEvents(status, category)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.events)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getEventById(eventId: String): Result<Event> {
        return try {
            val response = api.getEventById(eventId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.event)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createEvent(event: CreateEventRequest): Result<Event> {
        return try {
            val token = prefs.getAuthToken()
            if (token != null) {
                val response = api.createEvent("Bearer $token", event)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!.event)
                } else {
                    Result.failure(Exception(response.message()))
                }
            } else {
                Result.failure(Exception("No autorizado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun attendEvent(eventId: String): Result<Boolean> {
        return try {
            val token = prefs.getAuthToken()
            if (token != null) {
                val response = api.attendEvent("Bearer $token", eventId)
                Result.success(response.isSuccessful)
            } else {
                Result.failure(Exception("No autorizado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelAttendance(eventId: String): Result<Boolean> {
        return try {
            val token = prefs.getAuthToken()
            if (token != null) {
                val response = api.cancelAttendance("Bearer $token", eventId)
                Result.success(response.isSuccessful)
            } else {
                Result.failure(Exception("No autorizado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyAttendances(): Result<List<Attendance>> {
        return try {
            val token = prefs.getAuthToken()
            if (token != null) {
                val response = api.getMyAttendances("Bearer $token")
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!.attendances)
                } else {
                    Result.failure(Exception(response.message()))
                }
            } else {
                Result.failure(Exception("No autorizado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getEventReviews(eventId: String): Result<List<Review>> {
        return try {
            val response = api.getEventReviews(eventId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.reviews)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createReview(eventId: String, rating: Int, comment: String): Result<Boolean> {
        return try {
            val token = prefs.getAuthToken()
            if (token != null) {
                val response = api.createReview(
                    "Bearer $token",
                    eventId,
                    CreateReviewRequest(rating, comment)
                )
                Result.success(response.isSuccessful)
            } else {
                Result.failure(Exception("No autorizado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}