package com.uilover.appointment.Activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.uilover.appointment.Adapter.AppointmentAdapter
import com.uilover.appointment.Domain.AppointmentModel
import com.uilover.appointment.databinding.ActivityAppointmentsBinding
import android.util.Log
class AppointmentsActivity : BaseActivity() {

    private lateinit var binding: ActivityAppointmentsBinding
    private lateinit var adapter: AppointmentAdapter
    private val appointmentList = mutableListOf<AppointmentModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppointmentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadAppointments()
    }

    private fun setupUI() {
        binding.apply {
            backBtn.setOnClickListener { finish() }

            recyclerViewAppointments.layoutManager =
                LinearLayoutManager(this@AppointmentsActivity)

            adapter = AppointmentAdapter(appointmentList) { appointment ->
                cancelAppointment(appointment)
            }

            recyclerViewAppointments.adapter = adapter
        }
    }

    private fun loadAppointments() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val uid = currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "Chưa đăng nhập", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBarTopDoctor.visibility = View.VISIBLE

        FirebaseDatabase.getInstance()
            .getReference("appointments")
            .orderByChild("userId")
            .equalTo(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                Log.d("Appointments", "UID: $uid")
                Log.d("Appointments", "Children count: ${snapshot.childrenCount}")

                appointmentList.clear()

                for (child in snapshot.children) {
                    try {
                        val appt = child.getValue(AppointmentModel::class.java)
                        if (appt != null) {
                            // Lưu key của node làm appointmentId
                            appt.appointmentId = child.key ?: ""
                            appointmentList.add(appt)
                        } else {
                            Log.e("Appointments", "Failed to parse appointment: ${child.key}")
                        }
                    } catch (e: Exception) {
                        Log.e("Appointments", "Error parsing appointment", e)
                    }
                }

                binding.progressBarTopDoctor.visibility = View.GONE

                if (appointmentList.isEmpty()) {
                    binding.emptyStateTxt.visibility = View.VISIBLE
                    binding.recyclerViewAppointments.visibility = View.GONE
                } else {
                    binding.emptyStateTxt.visibility = View.GONE
                    binding.recyclerViewAppointments.visibility = View.VISIBLE
                    adapter.notifyDataSetChanged()
                }
            }
            .addOnFailureListener { exception ->
                binding.progressBarTopDoctor.visibility = View.GONE
                Log.e("Appointments", "Failed to load appointments", exception)
                Toast.makeText(this, "Không thể tải lịch hẹn", Toast.LENGTH_SHORT).show()
            }
    }


    private fun cancelAppointment(appointment: AppointmentModel) {
        if (appointment.appointmentId.isEmpty()) return

        FirebaseDatabase.getInstance()
            .getReference("appointments")
            .child(appointment.appointmentId)
            .child("status")
            .setValue("Cancelled")
            .addOnSuccessListener {
                Toast.makeText(this, "Đã hủy lịch hẹn", Toast.LENGTH_SHORT).show()
                loadAppointments()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Hủy lịch hẹn thất bại", Toast.LENGTH_SHORT).show()
            }
    }
}
