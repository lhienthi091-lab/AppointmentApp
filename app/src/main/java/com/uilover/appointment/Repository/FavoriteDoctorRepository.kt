package com.uilover.appointment.Repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.FirebaseDatabase
import com.uilover.appointment.Data.Entity.FavoriteDoctorEntity

class FavoriteDoctorRepository {

    private val db = FirebaseDatabase.getInstance().getReference("favorite_doctors")

    private val favoritesLive = MutableLiveData<List<FavoriteDoctorEntity>>()

    fun getAllFavorites(): LiveData<List<FavoriteDoctorEntity>> {
        db.get().addOnSuccessListener { snapshot ->
            val list = snapshot.children.mapNotNull { it.getValue(FavoriteDoctorEntity::class.java) }
            favoritesLive.postValue(list)
        }
        return favoritesLive
    }

    fun insert(doctor: FavoriteDoctorEntity) {
        val id = doctor.doctorId?.toString() ?: return
        db.child(id).setValue(doctor)
    }

    fun delete(doctor: FavoriteDoctorEntity) {
        val id = doctor.doctorId?.toString() ?: return
        db.child(id).removeValue()
    }

    fun deleteById(doctorId: Int) {
        db.child(doctorId.toString()).removeValue()
    }

    fun isFavorite(doctorId: Int): LiveData<Boolean> {
        val result = MutableLiveData<Boolean>()
        db.child(doctorId.toString()).get().addOnSuccessListener { snapshot ->
            result.postValue(snapshot.exists())
        }
        return result
    }

    fun deleteAllFavoriteDoctors() {
        db.removeValue()
    }
}
