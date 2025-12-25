package com.uilover.appointment.Repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.uilover.appointment.Data.Entity.AppointmentEntity

class AppointmentRepository {

    private val db = FirebaseDatabase.getInstance().getReference("appointments")
    private val auth = FirebaseAuth.getInstance()

    /* ================== CREATE ================== */

    fun saveAppointment(
        appointment: AppointmentEntity,
        onResult: (Boolean) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: return onResult(false)
        val id = db.push().key ?: return onResult(false)

        appointment.id = id
        appointment.userId = uid        // ⭐ BẮT BUỘC
        appointment.status = "Pending"  // ⭐ mặc định

        db.child(id)
            .setValue(appointment)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    /* ================== READ ================== */

    /** Lấy lịch hẹn của user đang đăng nhập */
    fun getAppointmentsByUser(
        onResult: (List<AppointmentEntity>) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: return onResult(emptyList())

        db.orderByChild("userId")
            .equalTo(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val list = mutableListOf<AppointmentEntity>()
                for (child in snapshot.children) {
                    val item = child.getValue(AppointmentEntity::class.java)
                    if (item != null) {
                        item.id = child.key ?: ""
                        list.add(item)
                    }
                }
                onResult(list)
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    /** Dùng cho Admin / Settings */
    fun getAllAppointments(
        onResult: (List<AppointmentEntity>) -> Unit
    ) {
        db.get()
            .addOnSuccessListener { snapshot ->
                val list = mutableListOf<AppointmentEntity>()
                for (child in snapshot.children) {
                    val item = child.getValue(AppointmentEntity::class.java)
                    if (item != null) {
                        item.id = child.key ?: ""
                        list.add(item)
                    }
                }
                onResult(list)
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    /* ================== UPDATE ================== */

    fun cancelAppointment(
        appointmentId: String,
        onResult: (Boolean) -> Unit
    ) {
        db.child(appointmentId)
            .child("status")
            .setValue("Cancelled")
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    /* ================== DELETE ================== */

    fun deleteAllAppointments(
        onResult: (Boolean) -> Unit
    ) {
        db.removeValue()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
