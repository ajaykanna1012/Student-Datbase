package com.example.studentdatabase.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.studentdatabase.R
import com.example.studentdatabase.databinding.ActivityLocationPickerBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import java.util.Locale

class LocationPickerActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityLocationPickerBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var googleMap: GoogleMap? = null

    // FIX 1: Use non-zero defaults (Chennai) so null check works correctly
    private var selectedLat: Double = 13.0827
    private var selectedLng: Double = 80.2707
    private var selectedAddress: String = ""

    private val requestLocationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) moveToCurrentLocation()
        else {
            Toast.makeText(this, "Location permission needed to auto-focus", Toast.LENGTH_SHORT).show()
            googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(13.0827, 80.2707), 14f))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.locationPickerMap) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.btnConfirmLocation.setOnClickListener {
            // FIX 2: Return address along with lat/lng
            val result = Intent().apply {
                putExtra("lat", selectedLat)
                putExtra("lng", selectedLng)
                putExtra("address", selectedAddress.ifEmpty {
                    String.format("%.6f, %.6f", selectedLat, selectedLng)
                })
            }
            setResult(Activity.RESULT_OK, result)
            finish()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isCompassEnabled = true
        map.uiSettings.isMyLocationButtonEnabled = false

        map.setOnCameraMoveStartedListener {
            binding.ivCenterPin.animate()
                .translationY(-18f)
                .scaleX(1.1f)
                .scaleY(1.1f)
                .setDuration(150)
                .start()
        }
        map.setOnCameraIdleListener {
            val center = map.cameraPosition.target
            selectedLat = center.latitude
            selectedLng = center.longitude

            binding.ivCenterPin.animate()
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(150)
                .start()

            updateAddressText(selectedLat, selectedLng)
        }

        checkLocationAndMove()
    }

    private fun updateAddressText(lat: Double, lng: Double) {
        binding.tvCoordinates.text = String.format(Locale.getDefault(), "%.6f, %.6f", lat, lng)

        Thread {
            try {
                val geocoder = Geocoder(this, Locale.getDefault())

                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)

                val label = if (!addresses.isNullOrEmpty() && addresses[0] != null) {
                    addresses[0].getAddressLine(0)
                        ?: String.format("%.6f, %.6f", lat, lng)
                } else {
                    String.format("%.6f, %.6f", lat, lng)
                }

                selectedAddress = label

                runOnUiThread {
                    binding.tvCoordinates.text = label
                }
            } catch (e: Exception) {
                selectedAddress = String.format("%.6f, %.6f", lat, lng)
                runOnUiThread {
                    binding.tvCoordinates.text = selectedAddress
                }
            }
        }.start()
    }

    private fun checkLocationAndMove() {
        val fine = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            moveToCurrentLocation()
        } else {
            requestLocationPermission.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            // Default to Chennai while waiting
            googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(13.0827, 80.2707), 14f))
        }
    }

    private fun moveToCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) return

        googleMap?.isMyLocationEnabled = true

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                // FIX 6: Update selectedLat/Lng immediately on location fetch
                selectedLat = location.latitude
                selectedLng = location.longitude

                googleMap?.animateCamera(
                    CameraUpdateFactory.newCameraPosition(
                        CameraPosition.Builder()
                            .target(LatLng(location.latitude, location.longitude))
                            .zoom(16f)
                            .build()
                    )
                )
            } else {
                googleMap?.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(13.0827, 80.2707), 14f)
                )
            }
        }.addOnFailureListener {
            googleMap?.animateCamera(
                CameraUpdateFactory.newLatLngZoom(LatLng(13.0827, 80.2707), 14f)
            )
        }
    }
}