package com.example.studentdatabase.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.studentdatabase.R
import com.example.studentdatabase.databinding.ItemStudentBinding
import com.example.studentdatabase.model.Student
import java.io.File

class StudentListAdapter(
    private val onItemClick: (Student) -> Unit
) : ListAdapter<Student, StudentListAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStudentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class ViewHolder(private val binding: ItemStudentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(student: Student) {
            binding.tvName.text = student.name

            val sub = buildString {
                if (student.classNum.isNotEmpty()) append("${student.classNum}th Std")
                if (student.section.isNotEmpty()) append(" - ${student.section}")
                if (student.schoolName.isNotEmpty()) append(" / ${student.schoolName}")
            }
            binding.tvSubInfo.text = sub.ifEmpty { "—" }

            val imageSource: Any? = when {
                student.photoPath.isEmpty() -> null
                student.photoPath.startsWith("content://") ||
                        student.photoPath.startsWith("file://") -> Uri.parse(student.photoPath)
                else -> {
                    val file = File(student.photoPath)
                    if (file.exists()) file else null
                }
            }

            Glide.with(binding.civPhoto.context)
                .load(imageSource)
                .placeholder(R.drawable.ic_camera_placeholder)
                .error(R.drawable.ic_camera_placeholder)
                .circleCrop()
                .into(binding.civPhoto)

            binding.root.setOnClickListener { onItemClick(student) }
            binding.ivArrow.setOnClickListener { onItemClick(student) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Student>() {
        override fun areItemsTheSame(a: Student, b: Student) = a.id == b.id
        override fun areContentsTheSame(a: Student, b: Student) = a == b
    }
}