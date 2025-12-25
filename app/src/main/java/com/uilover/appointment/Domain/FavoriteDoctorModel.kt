package com.uilover.appointment.Domain

data class FavoriteDoctorModel(
    var id: String = "",
    var userId: String = "",
    var doctorId: Int = 0,
    var name: String = "",
    var address: String = "",
    var biography: String = "",
    var picture: String = "",
    var special: String = "",
    var experience: Int = 0,
    var location: String = "",
    var mobile: String = "",
    var patients: String = "",
    var rating: Double = 0.0,
    var site: String = "",
    var addedAt: Long = System.currentTimeMillis()
)