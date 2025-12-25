package com.uilover.appointment.Activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.uilover.appointment.Adapter.RecentAppointmentAdapter
import com.uilover.appointment.R
//import com.uilover.appointment.ViewModel.FirebaseViewModel
import com.uilover.appointment.databinding.ActivityAccountBinding
import com.uilover.appointment.Activity.EditProfileActivity

class AccountActivity : BaseActivity() {
    private lateinit var binding: ActivityAccountBinding
//    private lateinit var adapter: RecentAppointmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
    }

    private fun setupUI() {
        binding.apply {
            backBtn.setOnClickListener { finish() }

            // Edit Profile
            editBtn.setOnClickListener {
                startActivity(Intent(this@AccountActivity, EditProfileActivity::class.java))
            }

            // Profile Image
            profileImageCard.setOnClickListener {
                Toast.makeText(
                    this@AccountActivity,
                    "Change profile photo - Coming soon",
                    Toast.LENGTH_SHORT
                ).show()
            }

            callEmergencyBtn.setOnClickListener {
            }


        }
    }

}