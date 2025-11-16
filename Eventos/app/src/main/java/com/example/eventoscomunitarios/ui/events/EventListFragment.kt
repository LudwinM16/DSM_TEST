package com.example.eventoscomunitarios.ui.events

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eventoscomunitarios.databinding.FragmentEventListBinding
import com.example.eventoscomunitarios.ui.adapters.EventsAdapter
import com.example.eventoscomunitarios.utils.gone
import com.example.eventoscomunitarios.utils.showSnackbar
import com.example.eventoscomunitarios.utils.visible

class EventListFragment : Fragment() {
    private var _binding: FragmentEventListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EventsViewModel by viewModels()
    private lateinit var eventsAdapter: EventsAdapter
    private var showMyEvents = false

    companion object {
        private const val ARG_SHOW_MY_EVENTS = "show_my_events"

        fun newInstance(showMyEvents: Boolean = false): EventListFragment {
            return EventListFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_SHOW_MY_EVENTS, showMyEvents)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showMyEvents = arguments?.getBoolean(ARG_SHOW_MY_EVENTS) ?: false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilters()
        setupSwipeRefresh()
        setupObservers()

        // Load initial data
        if (showMyEvents) {
            viewModel.loadMyAttendances()
        } else {
            viewModel.loadEvents()
        }
    }

    private fun setupRecyclerView() {
        eventsAdapter = EventsAdapter { event ->
            val intent = Intent(requireContext(), EventDetailActivity::class.java)
            intent.putExtra("event", event)
            startActivity(intent)
        }

        binding.eventsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = eventsAdapter
        }
    }

    private fun setupFilters() {
        // Category filter
        val categories = listOf("Todos", "General", "Deportes", "Cultura", "Educación", "Social")
        val categoryAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpinner.adapter = categoryAdapter

        binding.categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val category = if (position == 0) null else categories[position]
                val status = if (binding.statusSpinner.selectedItemPosition == 0) {
                    null
                } else {
                    binding.statusSpinner.selectedItem.toString().lowercase()
                }
                viewModel.loadEvents(status, category)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Status filter
        val statuses = listOf("Todos", "Upcoming", "Ongoing", "Completed")
        val statusAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            statuses
        )
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.statusSpinner.adapter = statusAdapter

        binding.statusSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val status = if (position == 0) null else statuses[position].lowercase()
                val category = if (binding.categorySpinner.selectedItemPosition == 0) {
                    null
                } else {
                    binding.categorySpinner.selectedItem.toString()
                }
                viewModel.loadEvents(status, category)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Hide filters for "My Events"
        if (showMyEvents) {
            binding.filtersLayout.gone()
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            if (showMyEvents) {
                viewModel.loadMyAttendances()
            } else {
                viewModel.loadEvents()
            }
        }
    }

    private fun setupObservers() {
        viewModel.events.observe(viewLifecycleOwner) { events ->
            if (!showMyEvents) {
                eventsAdapter.submitList(events)
                binding.emptyView.visibility = if (events.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        viewModel.myAttendances.observe(viewLifecycleOwner) { attendances ->
            if (showMyEvents) {
                // Aquí deberías convertir attendances a eventos o crear un adapter diferente
                binding.emptyView.visibility = if (attendances.isEmpty()) View.VISIBLE else View.GONE
                binding.emptyTextView.text = "No tienes eventos registrados"
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.swipeRefreshLayout.isRefreshing = isLoading
            if (isLoading) {
                binding.progressBar.visible()
            } else {
                binding.progressBar.gone()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                binding.root.showSnackbar(it)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}