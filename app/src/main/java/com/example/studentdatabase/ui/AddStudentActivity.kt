package com.example.studentdatabase.ui

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.example.studentdatabase.R
import com.example.studentdatabase.databinding.ActivityAddStudentBinding
import com.example.studentdatabase.db.DatabaseHelper
import com.example.studentdatabase.db.SessionManager
import com.example.studentdatabase.model.Student
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddStudentActivity() : AppCompatActivity() {

    private lateinit var binding: ActivityAddStudentBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    private var capturedPhotoPath: String = ""
    private var address: String = ""
    private var selectedLat: Double = 0.0
    private var selectedLng: Double = 0.0

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            // FIX: Persist URI permission so Glide can load it after activity resume
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            contentResolver.takePersistableUriPermission(uri, flag)

            capturedPhotoPath = uri.toString()

            Glide.with(this)
                .load(uri)
                .circleCrop()
                .placeholder(R.drawable.ic_image_placeholder)
                .into(binding.ivStudentPhoto)

            binding.tvPhotoHint.visibility = View.GONE
            binding.ivCameraBadge.visibility = View.GONE  // hide after photo picked
        }
    }
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && capturedPhotoPath.isNotEmpty()) {
            loadPhotoFromPath(capturedPhotoPath)
            binding.tvPhotoHint.visibility = View.GONE
            binding.ivCameraBadge.visibility = View.GONE
        } else {
            Toast.makeText(this, "Failed to capture photo", Toast.LENGTH_SHORT).show()
        }
    }
    private val locationPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedLat  = result.data?.getDoubleExtra("lat", 0.0) ?: 0.0
            selectedLng  = result.data?.getDoubleExtra("lng", 0.0) ?: 0.0
            // FIX: Use orEmpty() instead of toString() to avoid "null" string
            address      = result.data?.getStringExtra("address").orEmpty()

            binding.tvLocationStatus.text = address.ifEmpty {
                String.format("%.6f, %.6f", selectedLat, selectedLng)
            }
            binding.tvLocationStatus.setTextColor(
                ContextCompat.getColor(this, R.color.accent_teal)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddStudentBinding.inflate(layoutInflater)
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

        // Class dropdown (1–12)
        val classAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            (1..12).map { it.toString() }
        )
        (binding.etClass as AutoCompleteTextView).setAdapter(classAdapter)

// Section dropdown (A–F)
        val sectionAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf("A", "B", "C", "D", "E", "F")
        )
        (binding.etSection as AutoCompleteTextView).setAdapter(sectionAdapter)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.framePhoto.setOnClickListener { openCamera() }
        binding.ivStudentPhoto.setOnClickListener { openCamera() }
        binding.etDob.setOnClickListener { showDatePicker() }
        binding.tilDob.setEndIconOnClickListener { showDatePicker() }
        binding.btnPickLocation.setOnClickListener {
            locationPickerLauncher.launch(Intent(this, LocationPickerActivity::class.java))
        }
        binding.btnSubmit.setOnClickListener { validateAndSubmit() }

    }

    private fun openPhotoPicker() {

        photoPickerLauncher.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    class AddStudentActivity() : AppCompatActivity() {

        private lateinit var binding: ActivityAddStudentBinding
        private lateinit var db: DatabaseHelper
        private lateinit var session: SessionManager

        private var capturedPhotoPath: String = ""
        private var address: String = ""
        private var selectedLat: Double = 0.0
        private var selectedLng: Double = 0.0

        private val photoPickerLauncher = registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->
            if (uri != null) {
                // FIX: Persist URI permission so Glide can load it after activity resume
                val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                contentResolver.takePersistableUriPermission(uri, flag)

                capturedPhotoPath = uri.toString()

                Glide.with(this)
                    .load(uri)
                    .circleCrop()
                    .placeholder(R.drawable.ic_image_placeholder)
                    .into(binding.ivStudentPhoto)

                binding.tvPhotoHint.visibility = View.GONE
                binding.ivCameraBadge.visibility = View.GONE  // hide after photo picked
            }
        }
        private val cameraLauncher = registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            if (success && capturedPhotoPath.isNotEmpty()) {
                loadPhotoFromPath(capturedPhotoPath)
                binding.tvPhotoHint.visibility = View.GONE
                binding.ivCameraBadge.visibility = View.GONE
            } else {
                Toast.makeText(this, "Failed to capture photo", Toast.LENGTH_SHORT).show()
            }
        }
        private val locationPickerLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                selectedLat  = result.data?.getDoubleExtra("lat", 0.0) ?: 0.0
                selectedLng  = result.data?.getDoubleExtra("lng", 0.0) ?: 0.0
                // FIX: Use orEmpty() instead of toString() to avoid "null" string
                address      = result.data?.getStringExtra("address").orEmpty()

                binding.tvLocationStatus.text = address.ifEmpty {
                    String.format("%.6f, %.6f", selectedLat, selectedLng)
                }
                binding.tvLocationStatus.setTextColor(
                    ContextCompat.getColor(this, R.color.accent_teal)
                )
            }
        }

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            binding = ActivityAddStudentBinding.inflate(layoutInflater)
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

            // Class dropdown (1–12)
            val classAdapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                (1..12).map { it.toString() }
            )
            (binding.etClass as AutoCompleteTextView).setAdapter(classAdapter)

// Section dropdown (A–F)
            val sectionAdapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                listOf("A", "B", "C", "D", "E", "F")
            )
            (binding.etSection as AutoCompleteTextView).setAdapter(sectionAdapter)
            binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

            binding.framePhoto.setOnClickListener { openCamera() }
            binding.ivStudentPhoto.setOnClickListener { openCamera() }
            binding.etDob.setOnClickListener { showDatePicker() }
            binding.tilDob.setEndIconOnClickListener { showDatePicker() }
            binding.btnPickLocation.setOnClickListener {
                locationPickerLauncher.launch(Intent(this, LocationPickerActivity::class.java))
            }
            binding.btnSubmit.setOnClickListener { validateAndSubmit() }

        }

        private fun openPhotoPicker() {

            photoPickerLauncher.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }
        private fun openCamera() {
            try {
                val photoFile = createImageFile()
                capturedPhotoPath = photoFile.absolutePath
                val photoUri = FileProvider.getUriForFile(
                    this,
                    "${packageName}.fileprovider",
                    photoFile
                )
                cameraLauncher.launch(photoUri)
            } catch (e: Exception) {
                Toast.makeText(this, "Error opening camera: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        /**
         * Load photo from file path (camera capture)
         */
        private fun loadPhotoFromPath(filePath: String) {
            Glide.with(this)
                .load(File(filePath))
                .circleCrop()
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(binding.ivStudentPhoto)
        }

        private fun createImageFile(): File {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            return File.createTempFile("STUDENT_${stamp}_", ".jpg", dir)
        }

        private fun showDatePicker() {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                binding.etDob.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
            }, cal.get(Calendar.YEAR) - 10, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        private fun validateAndSubmit() {
            val name = binding.etName.text.toString().trim()

            if (capturedPhotoPath.isEmpty()) {
                Toast.makeText(this, "Please capture a photo (mandatory)", Toast.LENGTH_SHORT).show()
                return
            }
            if (name.isEmpty()) { binding.tilName.error = "Name is mandatory"; return }
            else binding.tilName.error = null
            if (selectedLat == 0.0 && selectedLng == 0.0) {
                Toast.makeText(this, "Please set a map location (mandatory)", Toast.LENGTH_SHORT).show()
                return
            }

            val student = Student(
                name          = name,
                photoPath     = capturedPhotoPath,
                latitude      = selectedLat,
                longitude     = selectedLng,
                address       = address,
                classNum      = binding.etClass.text.toString().trim(),
                section       = binding.etSection.text.toString().trim(),
                schoolName    = binding.etSchoolName.text.toString().trim(),
                gender        = if (binding.rbMale.isChecked) "Male" else "Female",
                dob           = binding.etDob.text.toString().trim(),
                bloodGroup    = binding.etBloodGroup.text.toString().trim(),
                fatherName    = binding.etFatherName.text.toString().trim(),
                motherName    = binding.etMotherName.text.toString().trim(),
                parentContact = binding.etParentContact.text.toString().trim(),
                address1      = binding.etAddress1.text.toString().trim(),
                address2      = binding.etAddress2.text.toString().trim(),
                city          = binding.etCity.text.toString().trim(),
                state         = binding.etState.text.toString().trim(),
                zip           = binding.etZip.text.toString().trim(),
                emergencyContact = binding.etEmergencyContact.text.toString().trim()
            )

            if (db.insertStudent(student, session.getUserId()) > 0) {
                Toast.makeText(this, "Student added successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to save student", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun openCamera() {

        val photoFile = createImageFile()

        val photoUri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            photoFile
        )

        capturedPhotoPath = photoFile.absolutePath

        cameraLauncher.launch(photoUri)
    }

    /**
     * Load photo from file path (camera capture)
     */
    private fun loadPhotoFromPath(filePath: String) {
        Glide.with(this)
            .load(File(filePath))
            .circleCrop()
            .placeholder(R.drawable.ic_image_placeholder)
            .error(R.drawable.ic_image_placeholder)
            .into(binding.ivStudentPhoto)
    }

    private fun createImageFile(): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("STUDENT_${stamp}_", ".jpg", dir)
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            binding.etDob.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
        }, cal.get(Calendar.YEAR) - 10, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun validateAndSubmit() {
        val name = binding.etName.text.toString().trim()

        if (capturedPhotoPath.isEmpty()) {
            Toast.makeText(this, "Please capture a photo (mandatory)", Toast.LENGTH_SHORT).show()
            return
        }
        if (name.isEmpty()) { binding.tilName.error = "Name is mandatory"; return }
        else binding.tilName.error = null
        if (selectedLat == 0.0 && selectedLng == 0.0) {
            Toast.makeText(this, "Please set a map location (mandatory)", Toast.LENGTH_SHORT).show()
            return
        }

        val student = Student(
            name          = name,
            photoPath     = capturedPhotoPath,
            latitude      = selectedLat,
            longitude     = selectedLng,
            address       = address,
            classNum      = binding.etClass.text.toString().trim(),
            section       = binding.etSection.text.toString().trim(),
            schoolName    = binding.etSchoolName.text.toString().trim(),
            gender        = if (binding.rbMale.isChecked) "Male" else "Female",
            dob           = binding.etDob.text.toString().trim(),
            bloodGroup    = binding.etBloodGroup.text.toString().trim(),
            fatherName    = binding.etFatherName.text.toString().trim(),
            motherName    = binding.etMotherName.text.toString().trim(),
            parentContact = binding.etParentContact.text.toString().trim(),
            address1      = binding.etAddress1.text.toString().trim(),
            address2      = binding.etAddress2.text.toString().trim(),
            city          = binding.etCity.text.toString().trim(),
            state         = binding.etState.text.toString().trim(),
            zip           = binding.etZip.text.toString().trim(),
            emergencyContact = binding.etEmergencyContact.text.toString().trim()
        )

        if (db.insertStudent(student, session.getUserId()) > 0) {
            Toast.makeText(this, "Student added successfully!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Failed to save student", Toast.LENGTH_SHORT).show()
        }
    }
}
