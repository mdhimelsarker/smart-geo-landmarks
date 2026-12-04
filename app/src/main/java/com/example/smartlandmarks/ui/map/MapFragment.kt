package com.example.smartlandmarks.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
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
import coil.load
import com.example.smartlandmarks.R
import com.example.smartlandmarks.data.local.entity.LandmarkEntity
import com.example.smartlandmarks.databinding.FragmentMapBinding
import com.example.smartlandmarks.location.LocationHelper
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker

class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MapViewModel by viewModels()
    private lateinit var locationHelper: LocationHelper
    private var selectedLandmark: LandmarkEntity? = null
    private var userMarker: Marker? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            moveToCurrentLocation()
        } else {
            Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        locationHelper = LocationHelper(requireContext())

        setupMap()
        observeViewModel()

        binding.fabMyLocation.setOnClickListener {
            checkPermissionAndMoveToLocation()
        }

        binding.btnDetailVisit.setOnClickListener {
            val landmark = selectedLandmark ?: return@setOnClickListener
            checkPermissionAndVisit(landmark)
        }
    }

    private fun setupMap() {
        Configuration.getInstance().userAgentValue = "SmartGeoTaggedLandmarksApp/1.0"
        
        // Use multiple OpenStreetMap mirror subdomains to prevent single-server rate limits / 403 blocks
        val osmMirrorTileSource = XYTileSource(
            "OSMMirrors",
            0, 19, 256, ".png",
            arrayOf(
                "https://a.tile.openstreetmap.org/",
                "https://b.tile.openstreetmap.org/",
                "https://c.tile.openstreetmap.org/"
            ),
            "© OpenStreetMap contributors"
        )
        binding.mapView.setTileSource(osmMirrorTileSource)
        binding.mapView.setMultiTouchControls(true)
        val mapController = binding.mapView.controller
        mapController.setZoom(7.0)
        // Center of Bangladesh
        mapController.setCenter(GeoPoint(23.6850, 90.3563))
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.activeLandmarks.collect { landmarks ->
                        updateMapMarkers(landmarks)
                    }
                }
                launch {
                    viewModel.toastMessage.collect { msg ->
                        Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
        viewModel.refreshLandmarks()
    }

    private fun updateMapMarkers(landmarks: List<LandmarkEntity>) {
        binding.mapView.overlays.removeAll { it is Marker && it != userMarker }

        for (item in landmarks) {
            val marker = Marker(binding.mapView)
            marker.position = GeoPoint(item.latitude, item.longitude)
            marker.title = item.title

            val colorHex = viewModel.getScoreColorHex(item.score, landmarks)
            val defaultIcon = ContextCompat.getDrawable(requireContext(), org.osmdroid.library.R.drawable.marker_default)?.mutate()
            defaultIcon?.setColorFilter(Color.parseColor(colorHex), PorterDuff.Mode.SRC_IN)
            marker.icon = defaultIcon

            marker.setOnMarkerClickListener { m, _ ->
                showLandmarkDetail(item)
                m.showInfoWindow()
                true
            }
            binding.mapView.overlays.add(marker)
        }
        binding.mapView.invalidate()
    }

    private fun showLandmarkDetail(item: LandmarkEntity) {
        selectedLandmark = item
        binding.cardDetail.visibility = View.VISIBLE
        binding.tvDetailTitle.text = item.title
        binding.tvDetailScoreBadge.text = String.format("Score: %.1f", item.score)
        binding.tvDetailVisitCount.text = "Visits: ${item.visitCount}"
        binding.tvDetailAvgDistance.text = item.averageDistance?.let {
            String.format("Avg Dist: %.1f m", it)
        } ?: "Avg Dist: N/A"
        binding.tvDetailCoords.text = String.format("%.4f° N, %.4f° E", item.latitude, item.longitude)

        if (!item.image.isNullOrEmpty()) {
            binding.ivDetailImage.load(item.image) {
                crossfade(true)
                placeholder(R.color.divider)
                error(R.color.divider)
            }
        } else {
            binding.ivDetailImage.setImageResource(R.color.divider)
        }
    }

    private fun checkPermissionAndMoveToLocation() {
        if (hasLocationPermission()) {
            moveToCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun moveToCurrentLocation() {
        lifecycleScope.launch {
            val loc = locationHelper.getCurrentLocation()
            if (loc != null) {
                val geoPoint = GeoPoint(loc.latitude, loc.longitude)
                binding.mapView.controller.animateTo(geoPoint, 15.0, 1000L)

                if (userMarker == null) {
                    userMarker = Marker(binding.mapView).apply {
                        title = "My Current Location"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    binding.mapView.overlays.add(userMarker)
                }
                userMarker?.position = geoPoint
                binding.mapView.invalidate()
            } else {
                Toast.makeText(requireContext(), "Unable to fetch current location", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkPermissionAndVisit(landmark: LandmarkEntity) {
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

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
