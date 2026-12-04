package com.example.smartlandmarks.ui.landmarks

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartlandmarks.MainActivity
import com.example.smartlandmarks.R
import com.example.smartlandmarks.data.local.entity.LandmarkEntity
import com.example.smartlandmarks.databinding.FragmentLandmarksBinding
import com.example.smartlandmarks.location.LocationHelper
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class LandmarksFragment : Fragment() {

    private var _binding: FragmentLandmarksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LandmarksViewModel by viewModels()
    private lateinit var adapter: LandmarkAdapter
    private lateinit var locationHelper: LocationHelper
    private var pendingVisitLandmark: LandmarkEntity? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            pendingVisitLandmark?.let { performVisit(it) }
        } else {
            Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLandmarksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        locationHelper = LocationHelper(requireContext())

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = LandmarkAdapter(
            onVisitClick = { landmark ->
                pendingVisitLandmark = landmark
                if (hasLocationPermission()) {
                    performVisit(landmark)
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            onMapClick = { landmark ->
                (activity as? MainActivity)?.navigateToMapTab(landmark.latitude, landmark.longitude)
            }
        )
        binding.rvLandmarks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLandmarks.adapter = adapter
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.searchQuery.value = s?.toString() ?: ""
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnSort.setOnClickListener {
            viewModel.toggleSortOrder()
        }

        binding.sliderMinScore.addOnChangeListener { _, value, _ ->
            viewModel.minScore.value = value
            binding.tvMinScoreFilter.text = String.format("Min Score: %.0f", value)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.filteredLandmarks.collect { list ->
                        adapter.submitList(list)
                        binding.tvEmptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    viewModel.isRefreshing.collect { refreshing ->
                        binding.swipeRefresh.isRefreshing = refreshing
                    }
                }
                launch {
                    viewModel.sortOrder.collect { order ->
                        binding.btnSort.text = if (order == SortOrder.HIGHEST_SCORE) {
                            getString(R.string.sort_highest_score)
                        } else {
                            getString(R.string.sort_lowest_score)
                        }
                    }
                }
                launch {
                    viewModel.toastMessage.collect { msg ->
                        Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun performVisit(landmark: LandmarkEntity) {
        lifecycleScope.launch {
            val loc = locationHelper.getCurrentLocation()
            if (loc != null) {
                viewModel.visitLandmark(landmark.id, landmark.title, loc.latitude, loc.longitude)
            } else {
                Toast.makeText(requireContext(), "Location unavailable. Cannot perform visit.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
