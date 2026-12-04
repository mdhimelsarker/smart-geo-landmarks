package com.example.smartlandmarks

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.smartlandmarks.data.repository.LandmarkRepository
import com.example.smartlandmarks.databinding.ActivityMainBinding
import com.example.smartlandmarks.ui.activity.ActivityFragment
import com.example.smartlandmarks.ui.addview.AddViewFragment
import com.example.smartlandmarks.ui.landmarks.LandmarksFragment
import com.example.smartlandmarks.ui.map.MapFragment
import com.example.smartlandmarks.util.NetworkUtils
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val mapFragment = MapFragment()
    private val landmarksFragment = LandmarksFragment()
    private val activityFragment = ActivityFragment()
    private val addViewFragment = AddViewFragment()
    private var activeFragment: Fragment = mapFragment

    private lateinit var repository: LandmarkRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = LandmarkRepository(this)

        setupFragments(savedInstanceState)
        setupBottomNavigation()
        observeNetwork()
    }

    private fun setupFragments(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction().apply {
                add(R.id.nav_host_fragment, addViewFragment, "4").hide(addViewFragment)
                add(R.id.nav_host_fragment, activityFragment, "3").hide(activityFragment)
                add(R.id.nav_host_fragment, landmarksFragment, "2").hide(landmarksFragment)
                add(R.id.nav_host_fragment, mapFragment, "1")
            }.commit()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_map -> {
                    switchFragment(mapFragment)
                    true
                }
                R.id.navigation_landmarks -> {
                    switchFragment(landmarksFragment)
                    true
                }
                R.id.navigation_activity -> {
                    switchFragment(activityFragment)
                    true
                }
                R.id.navigation_add_view -> {
                    switchFragment(addViewFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun switchFragment(target: Fragment) {
        if (activeFragment != target) {
            supportFragmentManager.beginTransaction()
                .hide(activeFragment)
                .show(target)
                .commit()
            activeFragment = target
        }
    }

    fun navigateToMapTab(lat: Double, lon: Double) {
        binding.bottomNavigation.selectedItemId = R.id.navigation_map
    }

    private fun observeNetwork() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                NetworkUtils.observeNetworkStatus(this@MainActivity).collect { isOnline ->
                    if (isOnline) {
                        binding.tvStatusBanner.text = getString(R.string.online_mode)
                        binding.tvStatusBanner.setBackgroundColor(Color.parseColor("#16A34A"))
                        repository.scheduleOfflineSyncWorker()
                    } else {
                        binding.tvStatusBanner.text = getString(R.string.offline_mode)
                        binding.tvStatusBanner.setBackgroundColor(Color.parseColor("#E11D48"))
                    }
                }
            }
        }
    }
}
