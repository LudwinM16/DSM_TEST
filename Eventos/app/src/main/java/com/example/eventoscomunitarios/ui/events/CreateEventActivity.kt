package com.example.eventoscomunitarios.ui.events

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.eventoscomunitarios.data.models.CreateEventRequest
import com.example.eventoscomunitarios.databinding.ActivityCreateEventBinding
import com.example.eventoscomunitarios.utils.gone
import com.example.eventoscomunitarios.utils.showToast
import com.example.eventoscomunitarios.utils.visible
import java.text.SimpleDateFormat
import java.util.*

class CreateEventActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateEventBinding
    private val viewModel: EventsViewModel by viewModels()

    private var selectedDate = ""
    private var selectedTime = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupListeners()
        setupObservers()
        setupCategorySpinner()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Crear Evento"
        }
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf("General", "Deportes", "Cultura", "Educación", "Social", "Tecnología", "Música", "Arte")
        binding.categorySpinner.setSelection(0)
    }

    private fun setupListeners() {
        binding.dateButton.setOnClickListener {
            showDatePicker()
        }

        binding.timeButton.setOnClickListener {
            showTimePicker()
        }

        binding.createButton.setOnClickListener {
            if (validateInput()) {
                createEvent()
            }
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                binding.progressBar.visible()
                binding.createButton.isEnabled = false
            } else {
                binding.progressBar.gone()
                binding.createButton.isEnabled = true
            }
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                showToast(it)
            }
        }

        viewModel.events.observe(this) {
            // Si el evento se creó exitosamente, cerrar la actividad
            showToast("Evento creado exitosamente")
            finish()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            selectedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
            binding.dateButton.text = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
        }, year, month, day).apply {
            datePicker.minDate = calendar.timeInMillis
            show()
        }
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
            binding.timeButton.text = selectedTime
        }, hour, minute, true).show()
    }

    private fun validateInput(): Boolean {
        var isValid = true

        if (binding.titleEditText.text.toString().trim().isEmpty()) {
            binding.titleInputLayout.error = "El título es requerido"
            isValid = false
        } else {
            binding.titleInputLayout.error = null
        }

        if (selectedDate.isEmpty()) {
            showToast("Por favor selecciona una fecha")
            isValid = false
        }

        if (selectedTime.isEmpty()) {
            showToast("Por favor selecciona una hora")
            isValid = false
        }

        if (binding.locationEditText.text.toString().trim().isEmpty()) {
            binding.locationInputLayout.error = "La ubicación es requerida"
            isValid = false
        } else {
            binding.locationInputLayout.error = null
        }

        return isValid
    }

    private fun createEvent() {
        val title = binding.titleEditText.text.toString().trim()
        val description = binding.descriptionEditText.text.toString().trim()
        val location = binding.locationEditText.text.toString().trim()
        val category = binding.categorySpinner.selectedItem.toString()
        val maxAttendeesText = binding.maxAttendeesEditText.text.toString().trim()
        val maxAttendees = if (maxAttendeesText.isNotEmpty()) {
            maxAttendeesText.toIntOrNull()
        } else {
            null
        }
        val imageUrl = binding.imageUrlEditText.text.toString().trim().ifEmpty { null }

        val eventRequest = CreateEventRequest(
            title = title,
            description = description,
            date = selectedDate,
            time = selectedTime,
            location = location,
            category = category,
            maxAttendees = maxAttendees,
            imageUrl = imageUrl
        )

        viewModel.createEvent(eventRequest)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}