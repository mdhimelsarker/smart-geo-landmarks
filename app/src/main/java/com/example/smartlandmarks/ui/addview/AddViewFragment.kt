package com.example.smartlandmarks.ui.addview

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.example.smartlandmarks.R
import com.example.smartlandmarks.databinding.FragmentAddViewBinding
import com.example.smartlandmarks.location.LocationHelper
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class AddViewFragment : Fragment() {

    private var _binding: FragmentAddViewBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddViewViewModel by viewModels()
    private lateinit var locationHelper: LocationHelper

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.setSelectedImage(it) }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            fetchGpsCoordinates()
        } else {
            Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddViewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        locationHelper = LocationHelper(requireContext())

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnPickImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnUseGps.setOnClickListener {
            if (hasLocationPermission()) {
                fetchGpsCoordinates()
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        binding.btnSubmitLandmark.setOnClickListener {
            val title = binding.etTitle.text?.toString() ?: ""
            val lat = binding.etLat.text?.toString() ?: ""
            val lon = binding.etLon.text?.toString() ?: ""
            viewModel.submitLandmark(title, lat, lon)
        }

        binding.btnDelete.setOnClickListener {
            val deleteIdStr = binding.etDeleteId.text?.toString() ?: ""
            if (deleteIdStr.isBlank()) {
                Toast.makeText(requireContext(), "Enter a Landmark ID to delete", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            AlertDialog.Builder(requireContext())
                .setTitle("Confirm Soft Delete")
                .setMessage("Are you sure you want to soft delete landmark #$deleteIdStr?")
                .setPositiveButton("Delete") { _, _ ->
                    viewModel.deleteLandmark(deleteIdStr)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.btnRestore.setOnClickListener {
            val restoreIdStr = binding.etRestoreId.text?.toString() ?: ""
            if (restoreIdStr.isBlank()) {
                Toast.makeText(requireContext(), "Enter a Landmark ID to restore", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.restoreLandmark(restoreIdStr)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.selectedImageUri.collect { uri ->
                        if (uri != null) {
                            binding.ivPreview.load(uri) {
                                crossfade(true)
                            }
                        } else {
                            binding.ivPreview.setImageResource(R.color.divider)
                        }
                    }
                }
                launch {
                    viewModel.message.collect { msg ->
                        Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun fetchGpsCoordinates() {
        lifecycleScope.launch {
            val loc = locationHelper.getCurrentLocation()
            if (loc != null) {
                binding.etLat.setText(String.format("%.6f", loc.latitude))
                binding.etLon.setText(String.format("%.6f", loc.longitude))
                Toast.makeText(requireContext(), "GPS coordinates loaded!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Could not retrieve GPS location", Toast.LENGTH_SHORT).show()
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
