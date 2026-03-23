package com.example.studentdatabase.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentdatabase.databinding.ActivitySignupBinding
import com.example.studentdatabase.db.DatabaseHelper
import com.example.studentdatabase.db.SessionManager

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        session = SessionManager(this)

        binding.btnSignUp.setOnClickListener { attemptSignUp() }

        binding.tvSignIn.setOnClickListener {
            // Go back to SignIn activity
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }

    /**
     * Attempt to register a new user with validation
     */
    private fun attemptSignUp() {
        val username = binding.etUsername.text.toString().trim()
        val phone    = binding.etPhone.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirm  = binding.etConfirmPassword.text.toString()

        var valid = true

        // Username validation
        if (username.isEmpty()) {
            binding.etUsername.error = "Username is required"
            valid = false
        } else if (username.length < 3) {
            binding.etUsername.error = "Username must be at least 3 characters"
            valid = false
        } else {
            binding.etUsername.error = null
        }

        // Phone validation
        if (phone.isEmpty()) {
            binding.etPhone.error = "Phone number is required"
            valid = false
        } else if (phone.length < 10) {
            binding.etPhone.error = "Enter valid 10-digit phone number"
            valid = false
        } else if (!phone.all { it.isDigit() }) {
            binding.etPhone.error = "Phone must contain only digits"
            valid = false
        } else {
            binding.etPhone.error = null
        }

        // Password validation
        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            valid = false
        } else if (password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            valid = false
        } else {
            binding.etPassword.error = null
        }

        // Confirm password validation
        if (confirm.isEmpty()) {
            binding.etConfirmPassword.error = "Please confirm password"
            valid = false
        } else if (password != confirm) {
            binding.etConfirmPassword.error = "Passwords don't match"
            valid = false
        } else {
            binding.etConfirmPassword.error = null
        }

        // If validation failed, don't proceed
        if (!valid) return

        // Check if username already exists in database
        if (db.isUsernameTaken(username)) {
            binding.etUsername.error = "Username already taken"
            Toast.makeText(this, "Username already taken. Choose a different one.", Toast.LENGTH_SHORT).show()
            return
        }

        // Attempt to register user
        val userId = db.registerUser(username, password, phone)

        if (userId > 0) {
            // Registration successful
            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()

            // Optionally auto-login after signup
            autoLoginAfterSignUp(username)

            // Navigate to MainActivity with clear back stack
            goToMainActivity()
        } else {
            // Registration failed
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Auto-login user after successful signup
     */
    private fun autoLoginAfterSignUp(username: String) {
        val password = binding.etPassword.text.toString()
        val userId = db.loginUser(username, password)

        if (userId > 0) {
            session.saveLogin(userId, username)
        }
    }

    /**
     * Navigate to MainActivity with clear back stack
     */
    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        // Clear the back stack so user can't navigate back to signup screen
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    /**
     * Prevent back button from closing the app on SignUp screen
     */
    override fun onBackPressed() {
        // Go back to SignIn activity instead of exiting
        startActivity(Intent(this, SignInActivity::class.java))
        finish()
    }
}