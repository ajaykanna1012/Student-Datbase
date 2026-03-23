package com.example.studentdatabase.model

data class Student(
    val id: Long = 0,
    val name: String = "",
    val photoPath: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val classNum: String = "",
    val section: String = "",
    val schoolName: String = "",
    val gender: String = "Male",
    val dob: String = "",
    val bloodGroup: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val parentContact: String = "",
    val address1: String = "",
    val address2: String = "",
    val city: String = "",
    val state: String = "",
    val zip: String = "",
    val emergencyContact: String = ""
)
