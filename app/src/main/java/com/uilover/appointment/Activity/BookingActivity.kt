package com.uilover.appointment.Activity

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.uilover.appointment.Adapter.TimeSlotAdapter
import com.uilover.appointment.Data.Entity.AppointmentEntity
import com.uilover.appointment.Domain.DoctorsModel
import com.uilover.appointment.ViewModel.AppointmentViewModel
import com.uilover.appointment.databinding.ActivityBookingBinding
import java.text.SimpleDateFormat
import java.util.*


class BookingActivity : BaseActivity() {

    private lateinit var binding: ActivityBookingBinding
    private lateinit var viewModel: AppointmentViewModel
    private lateinit var doctor: DoctorsModel

    private var selectedDate = ""
    private var selectedTime = ""

    private val timeSlots = listOf(
        "09:00", "09:30", "10:00", "10:30",
        "11:00", "11:30", "14:00", "14:30",
        "15:00", "15:30", "16:00", "16:30"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔐 Check login
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (!getDoctorData()) return

        viewModel = ViewModelProvider(this)[AppointmentViewModel::class.java]

        setupUI()
        setupTimeSlots()
        observeViewModel()
        loadUserInfo()
    }

    private fun loadUserInfo() {
        val uid = FirebaseAuth.getInstance().uid ?: return
        FirebaseDatabase.getInstance().getReference("users").child(uid)
            .get()
            .addOnSuccessListener {
                binding.nameEditText.setText(it.child("fullName").value?.toString() ?: "")
                binding.emailEditText.setText(it.child("email").value?.toString() ?: "")
                binding.phoneEditText.setText(it.child("phone").value?.toString() ?: "")
            }
    }

    private fun getDoctorData(): Boolean {
        val data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("doctor_object", DoctorsModel::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("doctor_object")
        }

        return if (data != null) {
            doctor = data
            true
        } else {
            Toast.makeText(this, "Lỗi dữ liệu bác sĩ", Toast.LENGTH_SHORT).show()
            finish()
            false
        }
    }

    private fun setupUI() = binding.apply {
        backBtn.setOnClickListener { finish() }

        doctorNameTxt.text = doctor.Name
        doctorSpecialTxt.text = doctor.Special
        Glide.with(this@BookingActivity).load(doctor.Picture).into(doctorImg)

        dateEditText.setOnClickListener { showDatePicker() }
        confirmBtn.setOnClickListener { validateAndBook() }
    }

    private fun setupTimeSlots() {
        binding.timeSlotRecyclerView.layoutManager = GridLayoutManager(this, 3)
        binding.timeSlotRecyclerView.adapter =
            TimeSlotAdapter(timeSlots) { selectedTime = it }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d ->
                cal.set(y, m, d)
                selectedDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)
                binding.dateEditText.setText(selectedDate)
                selectedTime = ""
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
            show()
        }
    }

    private fun validateAndBook() {

        if (!::doctor.isInitialized) {
            Toast.makeText(this, "Lỗi dữ liệu bác sĩ", Toast.LENGTH_SHORT).show()
            return
        }

        val name = binding.nameEditText.text.toString().trim()
        val phone = binding.phoneEditText.text.toString().trim()
        val email = binding.emailEditText.text.toString().trim()
        val notes = binding.notesEditText.text.toString().trim()

        when {
            name.isEmpty() -> {
                Toast.makeText(this, "Vui lòng nhập tên", Toast.LENGTH_SHORT).show()
            }

            phone.isEmpty() -> {
                Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show()
            }

            email.isEmpty() -> {
                Toast.makeText(this, "Vui lòng nhập email", Toast.LENGTH_SHORT).show()
            }

            selectedDate.isEmpty() -> {
                Toast.makeText(this, "Vui lòng chọn ngày", Toast.LENGTH_SHORT).show()
            }

            selectedTime.isEmpty() -> {
                Toast.makeText(this, "Vui lòng chọn giờ", Toast.LENGTH_SHORT).show()
            }

            else -> {

                // ✅ ĐẶT ĐÚNG CHỖ NÀY
                val appointment = AppointmentEntity(
                    userId = FirebaseAuth.getInstance().uid ?: "",
                    doctorId = doctor.Id.toString(),
                    doctorName = doctor.Name,
                    doctorSpecial = doctor.Special,
                    doctorPicture = doctor.Picture,
                    appointmentDate = selectedDate,
                    appointmentTime = selectedTime,
                    patientName = name,
                    patientPhone = phone,
                    patientEmail = email,
                    notes = notes,
                    status = "Pending"
                )


                // 🔥 GỌI VIEWMODEL
                viewModel.bookAppointment(appointment)
            }
        }
    }


    private fun observeViewModel() {
        viewModel.bookingSuccess.observe(this) {
            Toast.makeText(
                this,
                if (it) "Đặt lịch thành công!" else "Đặt lịch thất bại",
                Toast.LENGTH_SHORT
            ).show()
            if (it) finish()
        }
    }
}
