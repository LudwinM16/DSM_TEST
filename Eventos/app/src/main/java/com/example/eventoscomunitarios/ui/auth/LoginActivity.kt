package com.example.eventoscomunitarios.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.eventoscomunitarios.R
import com.example.eventoscomunitarios.databinding.ActivityLoginBinding
import com.example.eventoscomunitarios.ui.main.MainActivity
import com.example.eventoscomunitarios.utils.gone
import com.example.eventoscomunitarios.utils.showToast
import com.example.eventoscomunitarios.utils.visible
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var callbackManager: CallbackManager
    private lateinit var auth: FirebaseAuth

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            account.idToken?.let { token ->
                viewModel.loginWithGoogle(token)
            }
        } catch (e: ApiException) {
            Log.e("LoginActivity", "Google sign in failed", e)
            showToast("Error al iniciar sesión con Google")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Verificar si ya está logueado
        if (viewModel.isLoggedIn()) {
            navigateToMain()
            return
        }

        setupGoogleSignIn()
        setupFacebookSignIn()
        setupObservers()
        setupListeners()
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupFacebookSignIn() {
        callbackManager = CallbackManager.Factory.create()

        LoginManager.getInstance().registerCallback(callbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(result: LoginResult) {
                    val token = result.accessToken.token
                    viewModel.loginWithFacebook(token)
                }

                override fun onCancel() {
                    showToast("Inicio de sesión cancelado")
                }

                override fun onError(error: FacebookException) {
                    Log.e("LoginActivity", "Facebook login error", error)
                    showToast("Error al iniciar sesión con Facebook")
                }
            })
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                binding.progressBar.visible()
                binding.loginButton.isEnabled = false
                binding.googleButton.isEnabled = false
                binding.facebookButton.isEnabled = false
            } else {
                binding.progressBar.gone()
                binding.loginButton.isEnabled = true
                binding.googleButton.isEnabled = true
                binding.facebookButton.isEnabled = true
            }
        }

        viewModel.loginState.observe(this) { result ->
            result.fold(
                onSuccess = {
                    showToast("Inicio de sesión exitoso")
                    navigateToMain()
                },
                onFailure = {
                    showToast("Error: ${it.message}")
                }
            )
        }

        viewModel.googleAuthState.observe(this) { result ->
            result.fold(
                onSuccess = { response ->
                    showToast("Bienvenido ${response.user?.displayName}")
                    navigateToMain()
                },
                onFailure = {
                    showToast("Error: ${it.message}")
                }
            )
        }

        viewModel.facebookAuthState.observe(this) { result ->
            result.fold(
                onSuccess = { response ->
                    showToast("Bienvenido ${response.user?.displayName}")
                    navigateToMain()
                },
                onFailure = {
                    showToast("Error: ${it.message}")
                }
            )
        }
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener {
            val email = binding.emailEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString().trim()

            if (validateInput(email, password)) {
                viewModel.login(email, password)
            }
        }

        binding.googleButton.setOnClickListener {
            signInWithGoogle()
        }

        binding.facebookButton.setOnClickListener {
            LoginManager.getInstance().logInWithReadPermissions(
                this,
                listOf("email", "public_profile")
            )
        }

        binding.registerTextView.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.emailInputLayout.error = "El email es requerido"
            return false
        }

        if (password.isEmpty()) {
            binding.passwordInputLayout.error = "La contraseña es requerida"
            return false
        }

        binding.emailInputLayout.error = null
        binding.passwordInputLayout.error = null
        return true
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        callbackManager.onActivityResult(requestCode, resultCode, data)
    }
}