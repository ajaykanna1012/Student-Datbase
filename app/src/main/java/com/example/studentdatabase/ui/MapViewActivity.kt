package com.example.studentdatabase.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.studentdatabase.R
import com.example.studentdatabase.databinding.ActivityMapViewBinding
import com.example.studentdatabase.db.DatabaseHelper
import com.example.studentdatabase.db.SessionManager
import com.example.studentdatabase.model.Student
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class MapViewActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapViewBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private var googleMap: GoogleMap? = null
    private val markerStudentMap = mutableMapOf<Marker, Student>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.statusBarColor = ContextCompat.getColor(this, R.color.text_primary)

        }
        db = DatabaseHelper(this)
        session = SessionManager(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // FIX 1: Removed dark map style — default Google Maps theme applied
        // No setMapStyle() call = clean default colors

        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isCompassEnabled = true

        map.setOnMarkerClickListener { marker ->
            marker.showInfoWindow()
            true
        }

        map.setOnInfoWindowClickListener { marker ->
            val student = markerStudentMap[marker] ?: return@setOnInfoWindowClickListener
            val uri = Uri.parse(
                "geo:${student.latitude},${student.longitude}?q=${student.latitude},${student.longitude}(${Uri.encode(student.name)})"
            )
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("com.google.android.apps.maps")
            }
            if (intent.resolveActivity(packageManager) != null) startActivity(intent)
            else startActivity(
                Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://maps.google.com/?q=${student.latitude},${student.longitude}"))
            )
        }

        loadStudentMarkers()
    }

    private fun loadStudentMarkers() {
        val map = googleMap ?: return
        map.clear()
        markerStudentMap.clear()

        val students = db.getAllStudents(session.getUserId())
        if (students.isEmpty()) {
            Toast.makeText(this, "No students with locations yet", Toast.LENGTH_SHORT).show()
            return
        }

        val boundsBuilder = LatLngBounds.Builder()
        var count = 0

        students.forEach { student ->
            if (student.latitude != 0.0 || student.longitude != 0.0) {
                val pos = LatLng(student.latitude, student.longitude)
                val bubble = createPhotoBubble(student.photoPath)
                val marker = map.addMarker(
                    MarkerOptions()
                        .position(pos)
                        .title(student.name)
                        .snippet("Tap to open in Maps")
                        .icon(BitmapDescriptorFactory.fromBitmap(bubble))
                        .anchor(0.5f, 1.0f)
                )
                marker?.let { markerStudentMap[it] = student }
                boundsBuilder.include(pos)
                count++
            }
        }

        if (count > 0) {
            try {
                map.animateCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 200))
            } catch (e: Exception) {
                students.firstOrNull()?.let {
                    map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(LatLng(it.latitude, it.longitude), 13f)
                    )
                }
            }
        }
    }

    private fun createPhotoBubble(photoPath: String): Bitmap {
        val size = 120
        val tailH = 30
        val border = 6f
        val accentColor = Color.parseColor("#1A6B73")  // teal to match app theme

        val output = Bitmap.createBitmap(size, size + tailH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        // Teal border circle
        canvas.drawCircle(
            size / 2f, size / 2f, size / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        )

        // FIX 2: Handle BOTH content:// URI and file path correctly
        val photo: Bitmap = loadBitmapFromPath(photoPath, size) ?: fallbackBitmap(size)

        val clipped = clipToCircle(photo, (size - border * 2).toInt())
        canvas.drawBitmap(clipped, border, border, null)

        // Tail / pointer
        val tail = Path().apply {
            moveTo(size / 2f - 14f, size - 2f)
            lineTo(size / 2f + 14f, size - 2f)
            lineTo(size / 2f, (size + tailH).toFloat())
            close()
        }
        canvas.drawPath(tail, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })

        return output
    }

    /**
     * FIX 2: Unified image loader — handles:
     *   • content:// URIs  (from PickVisualMedia)
     *   • file:// URIs
     *   • plain file paths  (/storage/…)
     */
    private fun loadBitmapFromPath(photoPath: String, size: Int): Bitmap? {
        if (photoPath.isEmpty()) return null

        return try {
            when {
                // content:// or file:// URI
                photoPath.startsWith("content://") || photoPath.startsWith("file://") -> {
                    val uri = Uri.parse(photoPath)
                    contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.let {
                            Bitmap.createScaledBitmap(it, size, size, true)
                        }
                    }
                }
                // Plain file path
                else -> {
                    val file = java.io.File(photoPath)
                    if (file.exists()) {
                        BitmapFactory.decodeFile(photoPath)?.let {
                            Bitmap.createScaledBitmap(it, size, size, true)
                        }
                    } else null
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun fallbackBitmap(size: Int): Bitmap =
        Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.parseColor("#D0E8EC")) // light teal fallback
        }

    private fun clipToCircle(src: Bitmap, size: Int): Bitmap {
        val scaled = Bitmap.createScaledBitmap(src, size, size, true)
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawARGB(0, 0, 0, 0)
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, 0f, 0f, paint)
        return out
    }

    override fun onResume() {
        super.onResume()
        if (googleMap != null) loadStudentMarkers()
    }
}