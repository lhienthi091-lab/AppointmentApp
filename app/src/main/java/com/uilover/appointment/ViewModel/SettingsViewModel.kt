package com.uilover.appointment.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.uilover.appointment.Data.Entity.AppointmentEntity
import com.uilover.appointment.Data.Entity.FavoriteDoctorEntity
import com.uilover.appointment.Repository.AppointmentRepository
import com.uilover.appointment.Repository.FavoriteDoctorRepository
import androidx.lifecycle.ViewModel
class SettingsViewModel : ViewModel() {

    private val apptRepository = AppointmentRepository()
    private val favDoctorRepository = FavoriteDoctorRepository()

    private val _allAppointments = MutableLiveData<List<AppointmentEntity>>()
    val allAppointments: LiveData<List<AppointmentEntity>> = _allAppointments

    private val _allFavoriteDoctors = MutableLiveData<List<FavoriteDoctorEntity>>()
    val allFavoriteDoctors: LiveData<List<FavoriteDoctorEntity>> = _allFavoriteDoctors

    private val _dataCleared = MutableLiveData<Boolean>()
    val dataCleared: LiveData<Boolean> = _dataCleared

    init {
        loadData()
    }

    private fun loadData() {
        apptRepository.getAllAppointments {
            _allAppointments.postValue(it)
        }

        favDoctorRepository.getAllFavorites()
            .observeForever {
                _allFavoriteDoctors.postValue(it)
            }
    }

    fun clearAllData() {
        apptRepository.deleteAllAppointments { apptDeleted ->
            if (!apptDeleted) {
                _dataCleared.postValue(false)
                return@deleteAllAppointments
            }

            try {
                favDoctorRepository.deleteAllFavoriteDoctors()
                _dataCleared.postValue(true)
            } catch (e: Exception) {
                _dataCleared.postValue(false)
            }
        }
    }
}
