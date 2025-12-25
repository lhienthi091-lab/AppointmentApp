package com.uilover.appointment.Activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.uilover.appointment.Adapter.FavoriteDoctorAdapter
import com.uilover.appointment.Domain.DoctorsModel
import com.uilover.appointment.Domain.FavoriteDoctorModel
import com.uilover.appointment.databinding.ActivityFavouriteBinding

class FavouriteActivity : BaseActivity() {

    private lateinit var binding: ActivityFavouriteBinding
    private val favoriteList = mutableListOf<FavoriteDoctorModel>()
    private lateinit var adapter: FavoriteDoctorAdapter
    private lateinit var favRef: DatabaseReference
    private var favListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavouriteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        setupFirebaseListener()
    }

    private fun setupRecyclerView() {
        adapter = FavoriteDoctorAdapter(favoriteList)
        binding.recyclerViewFavorites.apply {
            layoutManager = LinearLayoutManager(this@FavouriteActivity)
            adapter = this@FavouriteActivity.adapter
        }
    }

    private fun setupActions() {
        binding.backBtn.setOnClickListener { finish() }
    }

    private fun setupFirebaseListener() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            android.util.Log.e("CHECK_APP", "Chưa đăng nhập!")
            return
        }

        favRef = FirebaseDatabase.getInstance().getReference("favorites").child(uid)

        favListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                favoriteList.clear()

                if (!snapshot.exists()) {
                    checkEmptyState()
                    adapter.notifyDataSetChanged()
                    return
                }

                for (child in snapshot.children) {
                    val savedId = child.key ?: continue // Ví dụ: "1", "2"

                    // --- SỬA ĐỔI QUAN TRỌNG TẠI ĐÂY ---
                    // Thay vì tìm trực tiếp child(savedId), ta tìm kiếm trong trường "Id"
                    val doctorsRef = FirebaseDatabase.getInstance().getReference("Doctors")

                    // Chuyển savedId sang số (Int/Double) vì trên Firebase Id thường lưu là số
                    val idNumber = savedId.toDoubleOrNull() ?: savedId.toIntOrNull() ?: savedId

                    // Câu lệnh: Tìm trong Doctors, ai có Id bằng với savedId thì lấy ra
                    val query = doctorsRef.orderByChild("Id").equalTo(idNumber.toString().toDouble())

                    query.addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(doctorSnap: DataSnapshot) {
                            // Vì là tìm kiếm, kết quả trả về là 1 danh sách (dù chỉ có 1 người)
                            if (doctorSnap.exists()) {
                                // Lấy phần tử đầu tiên tìm thấy
                                val node = doctorSnap.children.first()
                                val doctor = node.getValue(DoctorsModel::class.java)

                                if (doctor != null) {
                                    val favDoctor = FavoriteDoctorModel(
                                        doctorId = doctor.Id,
                                        name = doctor.Name,
                                        special = doctor.Special,
                                        picture = doctor.Picture,
                                        rating = doctor.Rating,
                                        address = doctor.Address,
                                        biography = doctor.Biography,
                                        experience = doctor.Expriense,
                                        location = doctor.Location,
                                        mobile = doctor.Mobile,
                                        patients = doctor.Patiens.toString(),
                                        site = doctor.Site
                                    )
                                    // Kiểm tra trùng lặp trước khi add
                                    if (favoriteList.none { it.doctorId == favDoctor.doctorId }) {
                                        favoriteList.add(favDoctor)
                                        adapter.notifyDataSetChanged() // Cập nhật ngay khi tìm thấy
                                    }
                                    checkEmptyState()
                                }
                            } else {
                                android.util.Log.e("CHECK_APP", "Vẫn không tìm thấy bác sĩ có Id: $savedId")
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {
                            android.util.Log.e("CHECK_APP", "Lỗi query: ${error.message}")
                        }
                    })
                }
            }

            override fun onCancelled(error: DatabaseError) {
            }
        }
        favRef.addValueEventListener(favListener!!)
    }
    private fun checkEmptyState() {
        if (favoriteList.isEmpty()) {
            binding.recyclerViewFavorites.visibility = View.GONE
            binding.emptyStateTxt.visibility = View.VISIBLE
        } else {
            binding.recyclerViewFavorites.visibility = View.VISIBLE
            binding.emptyStateTxt.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        favListener?.let { favRef.removeEventListener(it) }
    }
}