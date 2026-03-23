package com.example.studentdatabase.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.studentdatabase.R
import com.example.studentdatabase.databinding.ActivityStudentDetailBinding
import com.example.studentdatabase.databinding.ItemDetailRowBinding
import com.example.studentdatabase.db.DatabaseHelper
import java.io.File

class StudentDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentDetailBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val studentId = intent.getLongExtra("student_id", -1L)
        if (studentId == -1L) { finish(); return }

        val student = db.getStudentById(studentId)
        if (student == null) {
            Toast.makeText(this, "Student not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Photo
        Glide.with(this)
            .load(if (student.photoPath.isNotEmpty()) File(student.photoPath) else R.drawable.ic_camera_placeholder)
            .placeholder(R.drawable.ic_camera_placeholder)
            .circleCrop()
            .into(binding.civPhoto)

        binding.tvName.text = student.name
        val classInfo = buildString {
            if (student.classNum.isNotEmpty()) append("${student.classNum}th Std")
            if (student.section.isNotEmpty()) append(" - ${student.section}")
            if (student.schoolName.isNotEmpty()) append(" / ${student.schoolName}")
        }
        binding.tvClassInfo.text = classInfo.ifEmpty { "—" }

        // Location
        binding.tvLocation.text = if (student.latitude != 0.0 || student.longitude != 0.0)
            student.address
        else "—"

//         Optional fields
        bindRow(binding.rowGender,   "Gender",             student.gender)
        bindRow(binding.rowDob,      "Date of Birth",      student.dob)
        bindRow(binding.rowBlood,    "Blood Group",        student.bloodGroup)
        bindRow(binding.rowFather,   "Father's Name",      student.fatherName)
        bindRow(binding.rowMother,   "Mother's Name",      student.motherName)
        bindRow(binding.rowContact,  "Parent Contact",     student.parentContact)
        val addr = listOf(student.address1, student.address2)
            .filter { it.isNotEmpty() }.joinToString(", ")
        bindRow(binding.rowAddress,  "Address",            addr)
        bindRow(binding.rowCity,     "City",               student.city)
        bindRow(binding.rowState,    "State",              student.state)
        bindRow(binding.rowZip,      "ZIP",                student.zip)
        bindRow(binding.rowEmergency,"Emergency Contact",  student.emergencyContact)
    }

    private fun bindRow(rowBinding: ItemDetailRowBinding, label: String, value: String) {
        rowBinding.tvRowLabel.text = label
        rowBinding.tvRowValue.text = value.ifEmpty { "—" }
    }
}
