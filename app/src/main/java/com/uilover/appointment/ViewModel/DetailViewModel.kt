package com.uilover.appointment.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.uilover.appointment.Data.Entity.FavoriteDoctorEntity
import com.uilover.appointment.Domain.DoctorsModel
import com.uilover.appointment.Repository.FavoriteDoctorRepository

class DetailViewModel (application: Application) : AndroidViewModel(application) {

    private val repository = FavoriteDoctorRepository()

    fun isFavorite(doctorId: Int): LiveData<Boolean> {
        return repository.isFavorite(doctorId)
    }

    fun toggleFavorite(doctor: DoctorsModel, isFavorite: Boolean) {
        if (isFavorite) {
            repository.deleteById(doctor.Id)
        } else {
            val favoriteEntity = FavoriteDoctorEntity(
                doctorId = doctor.Id,
                name = doctor.Name,
                special = doctor.Special,
                picture = doctor.Picture,
                rating = doctor.Rating,
                experience = doctor.Expriense,
                address = doctor.Address,
                mobile = doctor.Mobile,
                site = doctor.Site,
                location = doctor.Location,
                biography = doctor.Biography,
                patients = doctor.Patiens
            )
            repository.insert(favoriteEntity)
        }
    }
}
