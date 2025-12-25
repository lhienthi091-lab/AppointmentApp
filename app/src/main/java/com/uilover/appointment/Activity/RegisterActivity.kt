package com.uilover.appointment.Activity


import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.FirebaseFirestore
import com.uilover.appointment.R
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    //    private lateinit var firestore: FirebaseFirestore
    private lateinit var database: FirebaseDatabase

    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvGoToLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)
        tvGoToLogin = findViewById(R.id.tvGoToLogin)
    }

    private fun setupListeners() {
        btnRegister.setOnClickListener {
            registerUser()
        }

        tvGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun registerUser() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val password = etPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        if (!validateInputs(fullName, email, phone, password, confirmPassword)) return

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val userId = auth.currentUser!!.uid
                saveUserToDatabase(userId, fullName, email, phone)
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Đăng ký thất bại: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun validateInputs(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ): Boolean {

        if (fullName.isEmpty()) {
            etFullName.error = "Vui lòng nhập họ tên"
            return false
        }

        if (email.isEmpty()) {
            etEmail.error = "Vui lòng nhập email"
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Email không hợp lệ"
            return false
        }

        if (phone.isEmpty()) {
            etPhone.error = "Vui lòng nhập số điện thoại"
            return false
        }

        if (password.length < 6) {
            etPassword.error = "Mật khẩu phải ≥ 6 ký tự"
            return false
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = "Mật khẩu không khớp"
            return false
        }

        return true
    }

    private fun saveUserToDatabase(
        userId: String,
        fullName: String,
        email: String,
        phone: String
    ) {
        val user = mapOf(
            "userId" to userId,
            "fullName" to fullName,
            "email" to email,
            "phone" to phone
        )

        database.getReference("users")
            .child(userId)
            .setValue(user)
            .addOnSuccessListener {
                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
            }
    }
}
