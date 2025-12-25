package com.uilover.appointment.Data.Entity

data class FavoriteDoctorEntity(
    var doctorId: Int? = null,
    var name: String? = null,
    var special: String? = null,
    var picture: String? = null,
    var rating: Double? = null,
    var experience: Int? = null,
    var address: String? = null,
    var mobile: String? = null,
    var site: String? = null,
    var location: String? = null,
    var biography: String? = null,
    var patients: String? = null,
    var addedAt: Long? = System.currentTimeMillis()
) {
    constructor() : this(
        null, null, null, null, null, null,
        null, null, null, null, null, null, null
    )
}