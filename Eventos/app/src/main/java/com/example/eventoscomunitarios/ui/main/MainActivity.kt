package com.example.eventoscomunitarios.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.eventoscomunitarios.R
import com.example.eventoscomunitarios.databinding.ActivityMainBinding
import com.example.eventoscomunitarios.ui.auth.LoginActivity
import com.example.eventoscomunitarios.ui.events.CreateEventActivity
import com.example.eventoscomunitarios.ui.events.EventListFragment
import com.example.eventoscomunitarios.ui.profile.ProfileFragment
import com.example.eventoscomunitarios.utils.PreferencesManager

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var prefs: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PreferencesManager(this)

        setupBottomNavigation()
        setupFab()

        // Cargar fragmento inicial
        if (savedInstanceState == null) {
            loadFragment(EventListFragment())
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_events -> {
                    loadFragment(EventListFragment())
                    true
                }
                R.id.navigation_my_events -> {
                    loadFragment(EventListFragment.newInstance(true))
                    true
                }
                R.id.navigation_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun setupFab() {
        binding.fabCreateEvent.setOnClickListener {
            startActivity(Intent(this, CreateEventActivity::class.java))
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun logout() {
        prefs.clearAll()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}