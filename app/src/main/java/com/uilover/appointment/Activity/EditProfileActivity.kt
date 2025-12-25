package com.uilover.appointment.Activity

import android.os.Bundle
import android.widget.Spinner
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.uilover.appointment.Data.Entity.UserEntity
import com.uilover.appointment.databinding.ActivityEditProfileBinding

class EditProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityEditProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Back
        binding.backBtn.setOnClickListener {
            finish()
        }

        // Save
        binding.saveBtn.setOnClickListener {
            saveProfile()
        }

        // Load dữ liệu cũ
        loadUserProfile()
    }

    /**
     * Lưu hồ sơ người dùng
     */
    private fun saveProfile() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val user = UserEntity(
            userId = uid,
            fullName = binding.fullNameEdt.text.toString(),
            email = binding.emailEdt.text.toString(),
            phone = binding.phoneEdt.text.toString(),
            dateOfBirth = binding.dobEdt.text.toString(),
//            gender = binding.genderSpinner.selectedItem.toString(),
//            address = binding.addressEdt.text.toString(),
//            bloodType = binding.bloodTypeSpinner.selectedItem.toString(),
//            allergies = binding.allergiesEdt.text.toString(),
//            emergencyContact = binding.emergencyContactEdt.text.toString(),
//            emergencyPhone = binding.emergencyPhoneEdt.text.toString(),
            updatedAt = System.currentTimeMillis()
        )

        FirebaseDatabase.getInstance()
            .getReference("users")
            .child(uid)
            .setValue(user)
            .addOnSuccessListener {
                Toast.makeText(this, "Cập nhật hồ sơ thành công", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi khi lưu dữ liệu", Toast.LENGTH_SHORT).show()
            }
    }

    /**
     * Load hồ sơ người dùng từ Firebase
     */
    private fun loadUserProfile() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseDatabase.getInstance()
            .getReference("users")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) return@addOnSuccessListener

                val user = snapshot.getValue(UserEntity::class.java) ?: return@addOnSuccessListener

                binding.fullNameEdt.setText(user.fullName)
                binding.emailEdt.setText(user.email)
                binding.phoneEdt.setText(user.phone)
                binding.dobEdt.setText(user.dateOfBirth)
//                binding.addressEdt.setText(user.address)
//                binding.allergiesEdt.setText(user.allergies)
//                binding.emergencyContactEdt.setText(user.emergencyContact)
//                binding.emergencyPhoneEdt.setText(user.emergencyPhone)
//
//                setSpinnerSelection(binding.genderSpinner, user.gender)
//                setSpinnerSelection(binding.bloodTypeSpinner, user.bloodType)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Không tải được dữ liệu người dùng", Toast.LENGTH_SHORT).show()
            }
    }

    /**
     * Set giá trị Spinner theo dữ liệu Firebase
     */
    private fun setSpinnerSelection(spinner: Spinner, value: String) {
        val adapter = spinner.adapter ?: return
        for (i in 0 until adapter.count) {
            if (adapter.getItem(i).toString() == value) {
                spinner.setSelection(i)
                break
            }
        }
    }
}
