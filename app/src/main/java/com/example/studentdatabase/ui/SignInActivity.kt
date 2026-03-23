package com.example.studentdatabase.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentdatabase.databinding.ActivitySigninBinding
import com.example.studentdatabase.db.DatabaseHelper
import com.example.studentdatabase.db.SessionManager

class SignInActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySigninBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySigninBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        // Check if user is already logged in
        if (session.isLoggedIn()) {
            goToMainActivity()
            return
        }

        binding.btnLogin.setOnClickListener { attemptLogin() }

        binding.tvSignUp.setOnClickListener {
            // Go to SignUp activity
            startActivity(Intent(this, SignUpActivity::class.java))
            // Don't finish - keep SignIn in back stack so user can return after signup
        }

        binding.tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Please contact administrator", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Attempt to login user with provided credentials
     */
    private fun attemptLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString()

        // Validate username
        if (username.isEmpty()) {
            binding.etUsername.error = "Username is required"
            return
        } else {
            binding.etUsername.error = null
        }

        // Validate password
        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            return
        } else {
            binding.etPassword.error = null
        }

        // Attempt login with database
        val userId = db.loginUser(username, password)

        if (userId > 0) {
            // Login successful - save session
            session.saveLogin(userId, username)
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()

            // Go to main activity and clear back stack
            goToMainActivity()
        } else {
            // Login failed
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()

            // Clear password field for security
            binding.etPassword.text.clear()
        }
    }


    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        // Clear the back stack so user can't go back to login screen with back button
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }


    override fun onBackPressed() {

        Toast.makeText(this, "Please log in to continue", Toast.LENGTH_SHORT).show()
    }
}