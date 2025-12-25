package com.uilover.appointment.Data.Entity

data class AppointmentEntity(

    var id: String = "",
    var userId: String = "",

    var doctorId: String = "",
    var doctorName: String = "",
    var doctorSpecial: String = "",
    var doctorPicture: String = "",

    var appointmentDate: String = "",
    var appointmentTime: String = "",

    var patientName: String = "",
    var patientPhone: String = "",
    var patientEmail: String = "",

    var notes: String = "",
    var status: String = "Pending"
)
