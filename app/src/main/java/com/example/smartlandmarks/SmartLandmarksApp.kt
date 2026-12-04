package com.example.smartlandmarks

import android.app.Application
import org.osmdroid.config.Configuration

class SmartLandmarksApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Configure OSMDroid user agent string as required by OpenStreetMap usage policy
        val prefs = getSharedPreferences("osmdroid", MODE_PRIVATE)
        Configuration.getInstance().load(this, prefs)
        Configuration.getInstance().userAgentValue = "SmartGeoTaggedLandmarksApp/1.0 (CSE489 Lab Exam)"
    }
}
