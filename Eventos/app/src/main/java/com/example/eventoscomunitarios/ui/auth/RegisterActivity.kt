package com.example.eventoscomunitarios.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.eventoscomunitarios.databinding.ActivityRegisterBinding
import com.example.eventoscomunitarios.ui.main.MainActivity
import com.example.eventoscomunitarios.utils.gone
import com.example.eventoscomunitarios.utils.showToast
import com.example.eventoscomunitarios.utils.visible

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                binding.progressBar.visible()
                binding.registerButton.isEnabled = false
            } else {
                binding.progressBar.gone()
                binding.registerButton.isEnabled = true
            }
        }

        viewModel.registerState.observe(this) { result ->
            result.fold(
                onSuccess = { response ->
                    showToast("Registro exitoso: ${response.message}")
                    navigateToMain()
                },
                onFailure = { error ->
                    showToast("Error: ${error.message}")
                }
            )
        }
    }

    private fun setupListeners() {
        binding.registerButton.setOnClickListener {
            val name = binding.nameEditText.text.toString().trim()
            val email = binding.emailEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString().trim()
            val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()

            if (validateInput(name, email, password, confirmPassword)) {
                viewModel.register(email, password, name)
            }
        }

        binding.loginTextView.setOnClickListener {
            finish() // Volver a LoginActivity
        }
    }

    private fun validateInput(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        var isValid = true

        if (name.isEmpty()) {
            binding.nameInputLayout.error = "El nombre es requerido"
            isValid = false
        } else {
            binding.nameInputLayout.error = null
        }

        if (email.isEmpty()) {
            binding.emailInputLayout.error = "El email es requerido"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailInputLayout.error = "Email inválido"
            isValid = false
        } else {
            binding.emailInputLayout.error = null
        }

        if (password.isEmpty()) {
            binding.passwordInputLayout.error = "La contraseña es requerida"
            isValid = false
        } else if (password.length < 6) {
            binding.passwordInputLayout.error = "La contraseña debe tener al menos 6 caracteres"
            isValid = false
        } else {
            binding.passwordInputLayout.error = null
        }

        if (confirmPassword.isEmpty()) {
            binding.confirmPasswordInputLayout.error = "Confirma tu contraseña"
            isValid = false
        } else if (password != confirmPassword) {
            binding.confirmPasswordInputLayout.error = "Las contraseñas no coinciden"
            isValid = false
        } else {
            binding.confirmPasswordInputLayout.error = null
        }

        return isValid
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}