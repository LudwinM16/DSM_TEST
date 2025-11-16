package com.example.eventoscomunitarios.ui.events

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.eventoscomunitarios.R
import com.example.eventoscomunitarios.data.models.Event
import com.example.eventoscomunitarios.databinding.ActivityEventDetailBinding
import com.example.eventoscomunitarios.databinding.DialogReviewBinding
import com.example.eventoscomunitarios.ui.adapters.ReviewsAdapter
import com.example.eventoscomunitarios.utils.*
import com.google.firebase.auth.FirebaseAuth

class EventDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEventDetailBinding
    private val viewModel: EventsViewModel by viewModels()
    private lateinit var currentEvent: Event
    private lateinit var reviewsAdapter: ReviewsAdapter
    private var isAttending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get event from intent
        currentEvent = intent.getParcelableExtra("event") ?: run {
            finish()
            return
        }

        setupToolbar()
        setupViews()
        setupRecyclerView()
        setupObservers()
        loadEventDetails()
        checkAttendanceStatus()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = currentEvent.title
        }
    }

    private fun setupViews() {
        binding.apply {
            // Event info
            titleTextView.text = currentEvent.title
            descriptionTextView.text = currentEvent.description.ifEmpty { "Sin descripción" }
            dateTextView.text = currentEvent.date.toFormattedDate()
            timeTextView.text = currentEvent.time
            locationTextView.text = currentEvent.location
            categoryChip.text = currentEvent.category

            // Attendees
            attendeesTextView.text = "${currentEvent.attendeesCount} asistentes"
            if (currentEvent.maxAttendees != null) {
                maxAttendeesTextView.text = "Máximo: ${currentEvent.maxAttendees}"
                val progress = (currentEvent.attendeesCount * 100) / currentEvent.maxAttendees!!
                attendeesProgressBar.progress = progress
            } else {
                maxAttendeesTextView.text = "Sin límite"
                attendeesProgressBar.gone()
            }

            // Rating
            ratingBar.rating = currentEvent.averageRating
            ratingTextView.text = String.format("%.1f (${currentEvent.ratingsCount} reseñas)", currentEvent.averageRating)

            // Organizer
            organizerNameTextView.text = currentEvent.organizerName

            // Load images
            if (!currentEvent.imageUrl.isNullOrEmpty()) {
                Glide.with(this@EventDetailActivity)
                    .load(currentEvent.imageUrl)
                    .placeholder(R.drawable.ic_event_placeholder)
                    .error(R.drawable.ic_event_placeholder)
                    .centerCrop()
                    .into(eventImageView)
            }

            if (!currentEvent.organizerPhoto.isNullOrEmpty()) {
                Glide.with(this@EventDetailActivity)
                    .load(currentEvent.organizerPhoto)
                    .placeholder(R.drawable.ic_person)
                    .error(R.drawable.ic_person)
                    .circleCrop()
                    .into(organizerPhotoImageView)
            }

            // Buttons
            attendButton.setOnClickListener {
                if (isAttending) {
                    cancelAttendance()
                } else {
                    attendEvent()
                }
            }

            writeReviewButton.setOnClickListener {
                showReviewDialog()
            }
        }
    }

    private fun setupRecyclerView() {
        reviewsAdapter = ReviewsAdapter()
        binding.reviewsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@EventDetailActivity)
            adapter = reviewsAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupObservers() {
        viewModel.currentEvent.observe(this) { event ->
            currentEvent = event
            setupViews()
        }

        viewModel.reviews.observe(this) { reviews ->
            reviewsAdapter.submitList(reviews)
            binding.noReviewsTextView.visibility = if (reviews.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                binding.root.showSnackbar(it)
            }
        }
    }

    private fun loadEventDetails() {
        viewModel.loadEventById(currentEvent.id)
        viewModel.loadEventReviews(currentEvent.id)
    }

    private fun checkAttendanceStatus() {
        viewModel.myAttendances.observe(this) { attendances ->
            isAttending = attendances.any { it.eventId == currentEvent.id }
            updateAttendButton()
        }
        viewModel.loadMyAttendances()
    }

    private fun updateAttendButton() {
        binding.attendButton.text = if (isAttending) {
            "Cancelar Asistencia"
        } else {
            "Asistir al Evento"
        }

        // Check if event is full
        if (!isAttending && currentEvent.maxAttendees != null &&
            currentEvent.attendeesCount >= currentEvent.maxAttendees!!) {
            binding.attendButton.isEnabled = false
            binding.attendButton.text = "Evento Lleno"
        }
    }

    private fun attendEvent() {
        viewModel.attendEvent(currentEvent.id)
    }

    private fun cancelAttendance() {
        AlertDialog.Builder(this)
            .setTitle("Cancelar Asistencia")
            .setMessage("¿Estás seguro que deseas cancelar tu asistencia?")
            .setPositiveButton("Sí") { _, _ ->
                viewModel.cancelAttendance(currentEvent.id)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showReviewDialog() {
        if (!isAttending) {
            showToast("Debes asistir al evento para dejar una reseña")
            return
        }

        val dialogBinding = DialogReviewBinding.inflate(layoutInflater)

        AlertDialog.Builder(this)
            .setTitle("Escribir Reseña")
            .setView(dialogBinding.root)
            .setPositiveButton("Enviar") { _, _ ->
                val rating = dialogBinding.ratingBar.rating.toInt()
                val comment = dialogBinding.commentEditText.text.toString()

                if (rating > 0) {
                    viewModel.createReview(currentEvent.id, rating, comment)
                } else {
                    showToast("Por favor selecciona una calificación")
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUserId == currentEvent.organizerId) {
            menuInflater.inflate(R.menu.menu_event_detail, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            R.id.action_edit -> {
                // TODO: Implement edit event
                showToast("Editar evento")
                true
            }
            R.id.action_delete -> {
                // TODO: Implement delete event
                showToast("Eliminar evento")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}