package com.example.eventoscomunitarios.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.eventoscomunitarios.data.models.AuthResponse
import com.example.eventoscomunitarios.data.models.User
import com.example.eventoscomunitarios.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(application)

    private val _loginState = MutableLiveData<Result<String>>()
    val loginState: LiveData<Result<String>> = _loginState

    private val _registerState = MutableLiveData<Result<AuthResponse>>()
    val registerState: LiveData<Result<AuthResponse>> = _registerState

    private val _googleAuthState = MutableLiveData<Result<AuthResponse>>()
    val googleAuthState: LiveData<Result<AuthResponse>> = _googleAuthState

    private val _facebookAuthState = MutableLiveData<Result<AuthResponse>>()
    val facebookAuthState: LiveData<Result<AuthResponse>> = _facebookAuthState

    private val _profileState = MutableLiveData<Result<User>>()
    val profileState: LiveData<Result<User>> = _profileState

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun register(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _registerState.value = repository.registerWithEmail(email, password, displayName)
            _isLoading.value = false
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _loginState.value = repository.loginWithEmail(email, password)
            _isLoading.value = false
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _googleAuthState.value = repository.loginWithGoogle(idToken)
            _isLoading.value = false
        }
    }

    fun loginWithFacebook(accessToken: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _facebookAuthState.value = repository.loginWithFacebook(accessToken)
            _isLoading.value = false
        }
    }

    fun getProfile() {
        viewModelScope.launch {
            _profileState.value = repository.getProfile()
        }
    }

    fun logout() {
        repository.logout()
    }

    fun isLoggedIn(): Boolean = repository.isLoggedIn()
}