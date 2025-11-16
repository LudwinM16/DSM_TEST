package com.example.eventoscomunitarios.ui.events

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.eventoscomunitarios.data.models.*
import com.example.eventoscomunitarios.data.repository.EventRepository
import kotlinx.coroutines.launch

class EventsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EventRepository(application)

    private val _events = MutableLiveData<List<Event>>()
    val events: LiveData<List<Event>> = _events

    private val _currentEvent = MutableLiveData<Event>()
    val currentEvent: LiveData<Event> = _currentEvent

    private val _myAttendances = MutableLiveData<List<Attendance>>()
    val myAttendances: LiveData<List<Attendance>> = _myAttendances

    private val _reviews = MutableLiveData<List<Review>>()
    val reviews: LiveData<List<Review>> = _reviews

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadEvents(status: String? = null, category: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getEvents(status, category).fold(
                onSuccess = { _events.value = it },
                onFailure = { _error.value = it.message }
            )
            _isLoading.value = false
        }
    }

    fun loadEventById(eventId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getEventById(eventId).fold(
                onSuccess = { _currentEvent.value = it },
                onFailure = { _error.value = it.message }
            )
            _isLoading.value = false
        }
    }

    fun createEvent(event: CreateEventRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.createEvent(event).fold(
                onSuccess = {
                    loadEvents() // Recargar lista de eventos
                },
                onFailure = { _error.value = it.message }
            )
            _isLoading.value = false
        }
    }

    fun attendEvent(eventId: String) {
        viewModelScope.launch {
            repository.attendEvent(eventId).fold(
                onSuccess = {
                    loadEventById(eventId) // Recargar detalles del evento
                    loadMyAttendances()
                },
                onFailure = { _error.value = it.message }
            )
        }
    }

    fun cancelAttendance(eventId: String) {
        viewModelScope.launch {
            repository.cancelAttendance(eventId).fold(
                onSuccess = {
                    loadEventById(eventId)
                    loadMyAttendances()
                },
                onFailure = { _error.value = it.message }
            )
        }
    }

    fun loadMyAttendances() {
        viewModelScope.launch {
            repository.getMyAttendances().fold(
                onSuccess = { _myAttendances.value = it },
                onFailure = { _error.value = it.message }
            )
        }
    }

    fun loadEventReviews(eventId: String) {
        viewModelScope.launch {
            repository.getEventReviews(eventId).fold(
                onSuccess = { _reviews.value = it },
                onFailure = { _error.value = it.message }
            )
        }
    }

    fun createReview(eventId: String, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.createReview(eventId, rating, comment).fold(
                onSuccess = {
                    loadEventReviews(eventId)
                    loadEventById(eventId)
                },
                onFailure = { _error.value = it.message }
            )
        }
    }
}