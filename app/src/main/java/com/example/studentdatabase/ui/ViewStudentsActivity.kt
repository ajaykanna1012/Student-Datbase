package com.example.studentdatabase.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentdatabase.R
import com.example.studentdatabase.adapter.StudentListAdapter
import com.example.studentdatabase.databinding.ActivityViewStudentsBinding
import com.example.studentdatabase.db.DatabaseHelper
import com.example.studentdatabase.db.SessionManager

class ViewStudentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewStudentsBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var adapter: StudentListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewStudentsBinding.inflate(layoutInflater)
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

        adapter = StudentListAdapter { student ->
            val intent = Intent(this, StudentDetailActivity::class.java)
            intent.putExtra("student_id", student.id)
            startActivity(intent)
        }

        binding.rvStudents.layoutManager = LinearLayoutManager(this)
        binding.rvStudents.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadStudents()
    }

    private fun loadStudents() {
        val students = db.getAllStudents(session.getUserId())
        adapter.submitList(students)
        binding.rvStudents.visibility = if (students.isEmpty()) View.GONE else View.VISIBLE
        binding.layoutEmpty.visibility = if (students.isEmpty()) View.VISIBLE else View.GONE
    }
}
