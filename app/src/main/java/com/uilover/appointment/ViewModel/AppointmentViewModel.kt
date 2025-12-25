package com.uilover.appointment.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.uilover.appointment.Data.Entity.AppointmentEntity
import com.uilover.appointment.Repository.AppointmentRepository

class AppointmentViewModel : ViewModel() {

    private val repo = AppointmentRepository()

    /* ===================== DATA ===================== */

    private val _appointments = MutableLiveData<List<AppointmentEntity>>()
    val appointments: LiveData<List<AppointmentEntity>> = _appointments

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _bookingSuccess = MutableLiveData<Boolean>()
    val bookingSuccess: LiveData<Boolean> = _bookingSuccess

    /* ===================== ACTIONS ===================== */

    /** Đặt lịch */
    fun bookAppointment(appointment: AppointmentEntity) {
        _isLoading.value = true

        repo.saveAppointment(appointment) { success ->
            _bookingSuccess.postValue(success)
            _isLoading.postValue(false)
        }
    }

    /** Lấy lịch hẹn của user đang đăng nhập */
    fun loadMyAppointments() {
        _isLoading.value = true

        repo.getAppointmentsByUser { list ->
            _appointments.postValue(list)
            _isLoading.postValue(false)
        }
    }

    /** Hủy lịch hẹn */
    fun cancelAppointment(appointmentId: String) {
        _isLoading.value = true

        repo.cancelAppointment(appointmentId) {
            loadMyAppointments() // refresh lại danh sách
        }
    }
}
