package com.example.studentdatabase.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.studentdatabase.model.Student

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "StudentDatabase.db"
        private const val DATABASE_VERSION = 1

        // Users table
        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USERNAME = "username"
        const val COL_PASSWORD = "password"
        const val COL_PHONE = "phone"

        // Students table
        const val TABLE_STUDENTS = "students"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_PHOTO_PATH = "photo_path"
        const val COL_LATITUDE = "latitude"
        const val COL_LONGITUDE = "longitude"
        const val COL_CLASS = "class_num"
        const val COL_SECTION = "section"
        const val COL_SCHOOL = "school_name"
        const val COL_GENDER = "gender"
        const val COL_DOB = "dob"
        const val COL_BLOOD_GROUP = "blood_group"
        const val COL_FATHER_NAME = "father_name"
        const val COL_MOTHER_NAME = "mother_name"
        const val COL_PARENT_CONTACT = "parent_contact"
        const val COL_ADDRESS1 = "address1"
        const val COL_ADDRESS2 = "address2"
        const val COL_CITY = "city"
        const val COL_STATE = "state"
        const val COL_ZIP = "zip"
        const val COL_EMERGENCY_CONTACT = "emergency_contact"
        const val COL_USER_REF = "user_id"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USERNAME TEXT UNIQUE NOT NULL,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL
            )
        """.trimIndent()

        val createStudentsTable = """
            CREATE TABLE $TABLE_STUDENTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_PHOTO_PATH TEXT NOT NULL,
                $COL_LATITUDE REAL NOT NULL,
                $COL_LONGITUDE REAL NOT NULL,
                $COL_CLASS TEXT DEFAULT '',
                $COL_SECTION TEXT DEFAULT '',
                $COL_SCHOOL TEXT DEFAULT '',
                $COL_GENDER TEXT DEFAULT 'Male',
                $COL_DOB TEXT DEFAULT '',
                $COL_BLOOD_GROUP TEXT DEFAULT '',
                $COL_FATHER_NAME TEXT DEFAULT '',
                $COL_MOTHER_NAME TEXT DEFAULT '',
                $COL_PARENT_CONTACT TEXT DEFAULT '',
                $COL_ADDRESS1 TEXT DEFAULT '',
                $COL_ADDRESS2 TEXT DEFAULT '',
                $COL_CITY TEXT DEFAULT '',
                $COL_STATE TEXT DEFAULT '',
                $COL_ZIP TEXT DEFAULT '',
                $COL_EMERGENCY_CONTACT TEXT DEFAULT '',
                $COL_USER_REF INTEGER,
                FOREIGN KEY($COL_USER_REF) REFERENCES $TABLE_USERS($COL_USER_ID)
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createStudentsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ─── USER OPERATIONS ────────────────────────────────────────────────────

    fun registerUser(username: String, password: String, phone: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
            put(COL_PASSWORD, password)
            put(COL_PHONE, phone)
        }
        return try {
            db.insertOrThrow(TABLE_USERS, null, values)
        } catch (e: Exception) {
            -1L
        } finally {
            db.close()
        }
    }

    fun loginUser(username: String, password: String): Long {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_USER_ID),
            "$COL_USERNAME = ? AND $COL_PASSWORD = ?",
            arrayOf(username, password),
            null, null, null
        )
        return if (cursor.moveToFirst()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID))
            cursor.close()
            db.close()
            id
        } else {
            cursor.close()
            db.close()
            -1L
        }
    }

    fun isUsernameTaken(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_USER_ID),
            "$COL_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        db.close()
        return exists
    }

    // ─── STUDENT OPERATIONS ─────────────────────────────────────────────────

    fun insertStudent(student: Student, userId: Long): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, student.name)
            put(COL_PHOTO_PATH, student.photoPath)
            put(COL_LATITUDE, student.latitude)
            put(COL_LONGITUDE, student.longitude)
            put(COL_CLASS, student.classNum)
            put(COL_SECTION, student.section)
            put(COL_SCHOOL, student.schoolName)
            put(COL_GENDER, student.gender)
            put(COL_DOB, student.dob)
            put(COL_BLOOD_GROUP, student.bloodGroup)
            put(COL_FATHER_NAME, student.fatherName)
            put(COL_MOTHER_NAME, student.motherName)
            put(COL_PARENT_CONTACT, student.parentContact)
            put(COL_ADDRESS1, student.address1)
            put(COL_ADDRESS2, student.address2)
            put(COL_CITY, student.city)
            put(COL_STATE, student.state)
            put(COL_ZIP, student.zip)
            put(COL_EMERGENCY_CONTACT, student.emergencyContact)
            put(COL_USER_REF, userId)
        }
        val id = db.insert(TABLE_STUDENTS, null, values)
        db.close()
        return id
    }

    fun getAllStudents(userId: Long): List<Student> {
        val students = mutableListOf<Student>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_STUDENTS,
            null,
            "$COL_USER_REF = ?",
            arrayOf(userId.toString()),
            null, null,
            "$COL_NAME ASC"
        )
        if (cursor.moveToFirst()) {
            do {
                students.add(cursorToStudent(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return students
    }

    fun getStudentById(id: Long): Student? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_STUDENTS, null,
            "$COL_ID = ?", arrayOf(id.toString()),
            null, null, null
        )
        val student = if (cursor.moveToFirst()) cursorToStudent(cursor) else null
        cursor.close()
        db.close()
        return student
    }

    private fun cursorToStudent(cursor: android.database.Cursor): Student {
        return Student(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)) ?: "",
            photoPath = cursor.getString(cursor.getColumnIndexOrThrow(COL_PHOTO_PATH)) ?: "",
            latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)),
            longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE)),
            classNum = cursor.getString(cursor.getColumnIndexOrThrow(COL_CLASS)) ?: "",
            section = cursor.getString(cursor.getColumnIndexOrThrow(COL_SECTION)) ?: "",
            schoolName = cursor.getString(cursor.getColumnIndexOrThrow(COL_SCHOOL)) ?: "",
            gender = cursor.getString(cursor.getColumnIndexOrThrow(COL_GENDER)) ?: "Male",
            dob = cursor.getString(cursor.getColumnIndexOrThrow(COL_DOB)) ?: "",
            bloodGroup = cursor.getString(cursor.getColumnIndexOrThrow(COL_BLOOD_GROUP)) ?: "",
            fatherName = cursor.getString(cursor.getColumnIndexOrThrow(COL_FATHER_NAME)) ?: "",
            motherName = cursor.getString(cursor.getColumnIndexOrThrow(COL_MOTHER_NAME)) ?: "",
            parentContact = cursor.getString(cursor.getColumnIndexOrThrow(COL_PARENT_CONTACT)) ?: "",
            address1 = cursor.getString(cursor.getColumnIndexOrThrow(COL_ADDRESS1)) ?: "",
            address2 = cursor.getString(cursor.getColumnIndexOrThrow(COL_ADDRESS2)) ?: "",
            city = cursor.getString(cursor.getColumnIndexOrThrow(COL_CITY)) ?: "",
            state = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATE)) ?: "",
            zip = cursor.getString(cursor.getColumnIndexOrThrow(COL_ZIP)) ?: "",
            emergencyContact = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMERGENCY_CONTACT)) ?: ""
        )
    }
}
