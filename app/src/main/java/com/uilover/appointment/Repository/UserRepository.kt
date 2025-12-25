package com.uilover.appointment.Repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.uilover.appointment.Data.Entity.UserEntity

class UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().getReference("users")

    /**
     * Tạo user trong Firebase Database nếu chưa tồn tại
     * Gọi sau khi login thành công
     */
    fun syncUserAfterLogin(onDone: () -> Unit) {
        val firebaseUser = auth.currentUser ?: return

        val uid = firebaseUser.uid
        val email = firebaseUser.email ?: ""

        db.child(uid).get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                val user = UserEntity(
                    userId = uid,
                    email = email,
                    fullName = "",
                    phone = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                db.child(uid).setValue(user)
            }
            onDone()
        }
    }
}
