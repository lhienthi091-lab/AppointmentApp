package com.uilover.appointment.Domain

data class AppointmentModel(
    var id: String = "",
    var userId: String = "",
    var appointmentDate: String = "",
    var appointmentTime: String = "",
    var doctorId: String = "",
    var doctorName: String = "",
    var doctorPicture: String = "",
    var doctorSpecial: String = "",
    var patientName: String = "",
    var patientEmail: String = "",
    var patientPhone: String = "",
    var status: String = "",
    var notes: String = "",
    var appointmentId: String = "" // key trong Firebase
)
