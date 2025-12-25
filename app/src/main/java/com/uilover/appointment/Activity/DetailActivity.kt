package com.uilover.appointment.Activity

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import com.bumptech.glide.Glide
import com.uilover.appointment.Domain.DoctorsModel
import com.uilover.appointment.databinding.ActivityDetailBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

import com.uilover.appointment.Domain.FavoriteDoctorModel

class DetailActivity : BaseActivity() {
    private lateinit var binding: ActivityDetailBinding
    private var item: DoctorsModel? = null // Thay đổi thành nullable và xử lý an toàn hơn
    private var isFavorite = false
    private lateinit var doctorId: String
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getBundle()

        // Kiểm tra xem dữ liệu đã được tải thành công chưa
        if (item == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy dữ liệu bác sĩ.", Toast.LENGTH_LONG).show()
            finish()
        }

    }

    private fun getBundle() {
        // CÁCH SỬ DỤNG AN TOÀN VÀ HIỆN ĐẠI HƠN:
        item = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("object", DoctorsModel::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("object")
        }

        val doctor = item ?: return // Kết thúc hàm nếu item là null
        doctorId = doctor.Id.toString() // hoặc doctor.Name nếu không có Id
        checkFavoriteStatus()

        binding.apply {
            titleTxt.text = doctor.Name
            specialTxt.text = doctor.Special
            patiensTxt.text = doctor.Patiens.toString()   // ✅ SỬA Ở ĐÂY
            bioTxt.text = doctor.Biography
            addressTxt.text = doctor.Address

            experienceTxt.text = "${doctor.Expriense} Years"
            ratingTxt.text = doctor.Rating.toString()

            backBtn.setOnClickListener { finish() }
            favBtn.setOnClickListener {
                toggleFavorite()
            }

            // CHỨC NĂNG CHUYỂN SANG BOOKING ACTIVITY (MAKE APPOINTMENT)
            makeBtn.setOnClickListener {

                FirebaseAuth.getInstance().signOut() // ép logout

                val intent = Intent(this@DetailActivity, LoginActivity::class.java)
                intent.putExtra("doctor_object", doctor)
                startActivity(intent)
            }




            websiteBtn.setOnClickListener {
                try {
                    val i = Intent(Intent.ACTION_VIEW)
                    i.data = Uri.parse(doctor.Site)
                    startActivity(i)
                } catch (e: Exception) {
                    Toast.makeText(this@DetailActivity, "Không thể mở website.", Toast.LENGTH_SHORT).show()
                }
            }

            messageBtn.setOnClickListener {
                try {
                    val uri = Uri.parse("smsto:${doctor.Mobile}")
                    val intent = Intent(Intent.ACTION_SENDTO, uri)
                    intent.putExtra("sms_body", "Xin chào, tôi muốn đặt lịch khám với Bác sĩ ${doctor.Name}.")
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this@DetailActivity, "Không thể gửi tin nhắn.", Toast.LENGTH_SHORT).show()
                }
            }

            callBtn.setOnClickListener {
                try {
                    // Cần trim để đảm bảo URI gọi điện thoại hợp lệ
                    val uri = "tel:" + doctor.Mobile.trim()
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse(uri))
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this@DetailActivity, "Không thể thực hiện cuộc gọi.", Toast.LENGTH_SHORT).show()
                }
            }

            directionBtn.setOnClickListener {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(doctor.Location))
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this@DetailActivity, "Không thể mở bản đồ.", Toast.LENGTH_SHORT).show()
                }
            }

            shareBtn.setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/plain"
                intent.putExtra(Intent.EXTRA_SUBJECT, "Thông tin Bác sĩ: ${doctor.Name}")
                intent.putExtra(
                    Intent.EXTRA_TEXT,
                    "Thông tin Bác sĩ: ${doctor.Name}, Địa chỉ: ${doctor.Address}, Liên hệ: ${doctor.Mobile}"
                )
                startActivity(Intent.createChooser(intent, "Chia sẻ thông tin"))
            }

            Glide.with(this@DetailActivity)
                .load(doctor.Picture)
                .into(img)
        }
    }

    private fun checkFavoriteStatus() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseDatabase.getInstance()
            .getReference("favorites")
            .child(uid)
            .child(doctorId)
            .get()
            .addOnSuccessListener {
                isFavorite = it.exists()
                updateFavoriteIcon()
            }
    }

    private fun toggleFavorite() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            goToLogin()
            return
        }

        val doctor = item ?: return

        if (isFavorite) {
            FirebaseDatabase.getInstance()
                .getReference("favorites")
                .child(uid)
                .child(doctor.Id.toString())
                .removeValue()
                .addOnSuccessListener {
                    isFavorite = false
                    updateFavoriteIcon()
                    Toast.makeText(this, "Đã bỏ yêu thích", Toast.LENGTH_SHORT).show()
                }
        } else {
            addToFavorite(doctor)
            isFavorite = true
            updateFavoriteIcon()
            Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show()
        }
        updateFavoriteIcon()
    }



    private fun updateFavoriteIcon() {
        if (isFavorite) {
            binding.favBtn.setImageResource(com.uilover.appointment.R.drawable.ic_favorite_red)
        } else {
            binding.favBtn.setImageResource(com.uilover.appointment.R.drawable.ic_favorite_border)
        }
    }

    private fun goToLogin() {
        Toast.makeText(
            this,
            "Vui lòng đăng nhập để đặt lịch",
            Toast.LENGTH_SHORT
        ).show()

        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
    private fun addToFavorite(doctor: DoctorsModel) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val ref = FirebaseDatabase.getInstance()
            .getReference("favorites")
            .child(userId)
            .child(doctor.Id.toString())

        val favorite = FavoriteDoctorModel(
            id = doctor.Id.toString(),
            userId = userId,
            doctorId = doctor.Id,
            name = doctor.Name,
            address = doctor.Address,
            biography = doctor.Biography,
            picture = doctor.Picture,
            special = doctor.Special,
            experience = doctor.Expriense,
            location = doctor.Location,
            mobile = doctor.Mobile,
            patients = doctor.Patiens.toString(),
            rating = doctor.Rating,
            site = doctor.Site
        )

        ref.setValue(favorite)
    }



}

