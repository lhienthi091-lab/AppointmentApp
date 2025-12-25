package com.uilover.appointment.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.uilover.appointment.ViewModel.SettingsViewModel
import com.uilover.appointment.databinding.ActivitySettingsBinding
import android.content.Intent
import com.uilover.appointment.Activity.AppointmentsActivity
import com.google.firebase.auth.FirebaseAuth



class SettingsActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var viewModel: SettingsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[SettingsViewModel::class.java]

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {

        // ← NÚT BACK
        binding.backBtn.setOnClickListener {
            finish()
        }

        // ← EDIT PROFILE
        binding.editProfileBtn.setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            startActivity(intent)
        }
        binding.myAppointmentsBtn.setOnClickListener {
            startActivity(
                Intent(this, AppointmentsActivity::class.java)
            )
        }
        // ← LOGOUT / XÓA DỮ LIỆU
        binding.logoutBtn.setOnClickListener {
            showLogoutDialog()
        }

    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Đăng xuất")
            .setMessage("Bạn có chắc chắn muốn đăng xuất không?")
            .setPositiveButton("Đăng xuất") { _, _ ->
                FirebaseAuth.getInstance().signOut()

                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)

                finish()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showDeleteDataDialog() {
        AlertDialog.Builder(this)
            .setTitle("Xóa toàn bộ dữ liệu?")
            .setMessage("Bạn có chắc muốn xóa toàn bộ lịch hẹn và bác sĩ yêu thích từ Firebase?")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.clearAllData()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun observeViewModel() {

        // Theo dõi số lượng lịch hẹn
        viewModel.allAppointments.observe(this) { list ->
            Toast.makeText(
                this,
                "Tổng số lịch hẹn: ${list.size}",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Theo dõi số lượng bác sĩ yêu thích
        viewModel.allFavoriteDoctors.observe(this) { list ->
            Toast.makeText(
                this,
                "Tổng số bác sĩ yêu thích: ${list.size}",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Theo dõi kết quả xóa dữ liệu
        viewModel.dataCleared.observe(this) { deleted ->
            if (deleted) {
                Toast.makeText(this, "Đã xóa toàn bộ dữ liệu Firebase!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Lỗi khi xóa dữ liệu!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
