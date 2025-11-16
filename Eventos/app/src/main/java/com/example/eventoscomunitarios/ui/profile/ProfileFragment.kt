package com.example.eventoscomunitarios.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.eventoscomunitarios.R
import com.example.eventoscomunitarios.databinding.FragmentProfileBinding
import com.example.eventoscomunitarios.ui.auth.AuthViewModel
import com.example.eventoscomunitarios.ui.auth.LoginActivity
import com.example.eventoscomunitarios.ui.main.MainActivity
import com.example.eventoscomunitarios.utils.gone
import com.example.eventoscomunitarios.utils.showSnackbar
import com.example.eventoscomunitarios.utils.visible

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupListeners()

        // Load profile
        viewModel.getProfile()
    }

    private fun setupObservers() {
        viewModel.profileState.observe(viewLifecycleOwner) { result ->
            result.fold(
                onSuccess = { user ->
                    binding.apply {
                        nameTextView.text = user.displayName
                        emailTextView.text = user.email
                        bioTextView.text = user.bio.ifEmpty { "Sin biografía" }

                        // Stats
                        eventsCreatedTextView.text = user.eventsCreated.toString()
                        eventsAttendedTextView.text = user.eventsAttended.toString()

                        // Organizer badge
                        if (user.isOrganizer) {
                            organizerBadge.visible()
                        } else {
                            organizerBadge.gone()
                        }

                        // Auth provider
                        authProviderTextView.text = when (user.authProvider) {
                            "google" -> "Conectado con Google"
                            "facebook" -> "Conectado con Facebook"
                            else -> "Email y contraseña"
                        }

                        // Profile photo
                        if (!user.photoURL.isNullOrEmpty()) {
                            Glide.with(requireContext())
                                .load(user.photoURL)
                                .placeholder(R.drawable.ic_person)
                                .error(R.drawable.ic_person)
                                .circleCrop()
                                .into(profileImageView)
                        } else {
                            profileImageView.setImageResource(R.drawable.ic_person)
                        }
                    }
                },
                onFailure = { error ->
                    binding.root.showSnackbar("Error al cargar perfil: ${error.message}")
                }
            )
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                binding.progressBar.visible()
                binding.contentLayout.gone()
            } else {
                binding.progressBar.gone()
                binding.contentLayout.visible()
            }
        }
    }

    private fun setupListeners() {
        binding.editProfileButton.setOnClickListener {
            // TODO: Implement edit profile
            binding.root.showSnackbar("Editar perfil - Próximamente")
        }

        binding.logoutButton.setOnClickListener {
            viewModel.logout()
            navigateToLogin()
        }

        binding.myEventsCard.setOnClickListener {
            // Navigate to my events tab
            (activity as? MainActivity)?.let { mainActivity ->
                mainActivity.binding.bottomNavigation.selectedItemId = R.id.navigation_my_events
            }
        }

        binding.settingsCard.setOnClickListener {
            // TODO: Implement settings
            binding.root.showSnackbar("Configuración - Próximamente")
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}