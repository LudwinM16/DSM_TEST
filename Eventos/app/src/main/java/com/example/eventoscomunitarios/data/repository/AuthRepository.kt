package com.example.eventoscomunitarios.data.repository

import android.content.Context
import com.example.eventoscomunitarios.data.api.RetrofitClient
import com.example.eventoscomunitarios.data.models.*
import com.example.eventoscomunitarios.utils.PreferencesManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FacebookAuthProvider
import kotlinx.coroutines.tasks.await

class AuthRepository(private val context: Context) {
    private val api = RetrofitClient.apiService
    private val auth = FirebaseAuth.getInstance()
    private val prefs = PreferencesManager(context)

    suspend fun registerWithEmail(email: String, password: String, displayName: String): Result<AuthResponse> {
        return try {
            // Primero crear usuario en Firebase
            val firebaseUser = auth.createUserWithEmailAndPassword(email, password).await()

            // Luego registrar en nuestra API
            val response = api.register(RegisterRequest(email, password, displayName))

            if (response.isSuccessful && response.body() != null) {
                // Obtener y guardar el token
                val token = firebaseUser.user?.getIdToken(false)?.await()?.token
                token?.let { prefs.saveAuthToken(it) }

                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithEmail(email: String, password: String): Result<String> {
        return try {
            val firebaseUser = auth.signInWithEmailAndPassword(email, password).await()
            val token = firebaseUser.user?.getIdToken(false)?.await()?.token

            if (token != null) {
                prefs.saveAuthToken(token)
                Result.success(token)
            } else {
                Result.failure(Exception("No se pudo obtener el token"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithGoogle(idToken: String): Result<AuthResponse> {
        return try {
            // Autenticar con Firebase
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val firebaseUser = auth.signInWithCredential(credential).await()

            // Obtener token de Firebase
            val firebaseToken = firebaseUser.user?.getIdToken(false)?.await()?.token

            if (firebaseToken != null) {
                // Enviar token a nuestra API
                val response = api.googleAuth(GoogleAuthRequest(firebaseToken))

                if (response.isSuccessful && response.body() != null) {
                    prefs.saveAuthToken(firebaseToken)
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception(response.message()))
                }
            } else {
                Result.failure(Exception("No se pudo obtener el token de Firebase"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithFacebook(accessToken: String): Result<AuthResponse> {
        return try {
            // Autenticar con Firebase
            val credential = FacebookAuthProvider.getCredential(accessToken)
            val firebaseUser = auth.signInWithCredential(credential).await()

            // Obtener token de Firebase
            val firebaseToken = firebaseUser.user?.getIdToken(false)?.await()?.token

            if (firebaseToken != null) {
                // Enviar token a nuestra API
                val response = api.facebookAuth(FacebookAuthRequest(firebaseToken))

                if (response.isSuccessful && response.body() != null) {
                    prefs.saveAuthToken(firebaseToken)
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception(response.message()))
                }
            } else {
                Result.failure(Exception("No se pudo obtener el token de Firebase"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProfile(): Result<User> {
        return try {
            val token = prefs.getAuthToken()
            if (token != null) {
                val response = api.getProfile("Bearer $token")
                if (response.isSuccessful && response.body()?.user != null) {
                    Result.success(response.body()!!.user!!)
                } else {
                    Result.failure(Exception("No se pudo obtener el perfil"))
                }
            } else {
                Result.failure(Exception("No hay token guardado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
        prefs.clearAuthToken()
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null && prefs.getAuthToken() != null

    fun getCurrentUserId(): String? = auth.currentUser?.uid
}