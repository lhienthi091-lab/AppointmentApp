package com.uilover.appointment.Data.Entity

data class UserEntity(
    var userId: String = "",
    var fullName: String = "",
    var email: String = "",
    var phone: String = "",
    var dateOfBirth: String = "",
    var gender: String = "",
    var address: String = "",
    var bloodType: String = "",
    var allergies: String = "",
    var emergencyContact: String = "",
    var emergencyPhone: String = "",
    var profileImageUrl: String = "",
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L
)
