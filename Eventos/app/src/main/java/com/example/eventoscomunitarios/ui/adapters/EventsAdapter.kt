package com.example.eventoscomunitarios.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.eventoscomunitarios.R
import com.example.eventoscomunitarios.data.models.Event
import com.example.eventoscomunitarios.databinding.ItemEventBinding
import com.example.eventoscomunitarios.utils.toFormattedDate

class EventsAdapter(
    private val onEventClick: (Event) -> Unit
) : ListAdapter<Event, EventsAdapter.EventViewHolder>(EventDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding, onEventClick)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class EventViewHolder(
        private val binding: ItemEventBinding,
        private val onEventClick: (Event) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(event: Event) {
            binding.apply {
                titleTextView.text = event.title
                descriptionTextView.text = event.description.ifEmpty { "Sin descripción" }
                dateTextView.text = event.date.toFormattedDate()
                timeTextView.text = event.time
                locationTextView.text = event.location
                categoryChip.text = event.category
                attendeesTextView.text = "${event.attendeesCount} asistentes"

                // Rating
                ratingBar.rating = event.averageRating
                ratingTextView.text = String.format("%.1f", event.averageRating)

                // Organizer info
                organizerNameTextView.text = event.organizerName

                // Load images
                if (!event.imageUrl.isNullOrEmpty()) {
                    Glide.with(itemView.context)
                        .load(event.imageUrl)
                        .placeholder(R.drawable.ic_event_placeholder)
                        .error(R.drawable.ic_event_placeholder)
                        .centerCrop()
                        .into(eventImageView)
                } else {
                    eventImageView.setImageResource(R.drawable.ic_event_placeholder)
                }

                if (!event.organizerPhoto.isNullOrEmpty()) {
                    Glide.with(itemView.context)
                        .load(event.organizerPhoto)
                        .placeholder(R.drawable.ic_person)
                        .error(R.drawable.ic_person)
                        .circleCrop()
                        .into(organizerPhotoImageView)
                } else {
                    organizerPhotoImageView.setImageResource(R.drawable.ic_person)
                }

                // Status badge
                when (event.status) {
                    "upcoming" -> {
                        statusChip.text = "Próximo"
                        statusChip.setChipBackgroundColorResource(R.color.status_upcoming)
                    }
                    "ongoing" -> {
                        statusChip.text = "En curso"
                        statusChip.setChipBackgroundColorResource(R.color.status_ongoing)
                    }
                    "completed" -> {
                        statusChip.text = "Finalizado"
                        statusChip.setChipBackgroundColorResource(R.color.status_completed)
                    }
                }

                // Max attendees
                if (event.maxAttendees != null) {
                    capacityTextView.text = "${event.attendeesCount}/${event.maxAttendees}"
                    if (event.attendeesCount >= event.maxAttendees) {
                        capacityTextView.setTextColor(itemView.context.getColor(R.color.error))
                    }
                } else {
                    capacityTextView.text = "Sin límite"
                }

                root.setOnClickListener {
                    onEventClick(event)
                }
            }
        }
    }

    class EventDiffCallback : DiffUtil.ItemCallback<Event>() {
        override fun areItemsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem == newItem
        }
    }
}