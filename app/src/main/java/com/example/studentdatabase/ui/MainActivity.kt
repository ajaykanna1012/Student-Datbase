package com.example.studentdatabase.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate

import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.studentdatabase.R
import com.example.studentdatabase.databinding.ActivityMainBinding
import com.example.studentdatabase.db.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.statusBarColor = ContextCompat.getColor(this, R.color.text_primary)

        }
        session = SessionManager(this)
        supportActionBar?.title = "Student Database"

        binding.cardAddStudent.setOnClickListener {
            startActivity(Intent(this, AddStudentActivity::class.java))
        }

        binding.cardViewStudent.setOnClickListener {
            startActivity(Intent(this, ViewStudentsActivity::class.java))
        }

        binding.cardMapView.setOnClickListener {
            startActivity(Intent(this, MapViewActivity::class.java))
        }
        binding.logout.setOnClickListener {

            val options = arrayOf("Logout", "Change Theme")

            AlertDialog.Builder(this)
                .setTitle("Select Option")
                .setItems(options) { _, which ->

                    when (which) {

                        0 -> { // Logout
                            AlertDialog.Builder(this)
                                .setTitle("Logout")
                                .setMessage("Are you sure you want to logout?")
                                .setPositiveButton("Logout") { _, _ ->
                                    session.logout()
                                    startActivity(Intent(this, SplashActivity::class.java))
                                    finishAffinity()
                                }
                                .setNegativeButton("Cancel", null)
                                .show()
                        }

                        1 -> { // Theme
                            showThemeDialog()
                        }
                    }
                }
                .show()
        }
    }

    private fun showThemeDialog() {

        val themes = arrayOf("Light Theme", "Dark Theme", "System Default")

        AlertDialog.Builder(this)
            .setTitle("Select Theme")
            .setItems(themes) { _, which ->

                when (which) {
                    0 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                    1 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    2 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                }
            }
            .show()
    }


}
