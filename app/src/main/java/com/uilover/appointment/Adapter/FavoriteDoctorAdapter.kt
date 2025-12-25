package com.uilover.appointment.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.request.RequestOptions
import com.uilover.appointment.Activity.DetailActivity
import com.uilover.appointment.Domain.DoctorsModel
import com.uilover.appointment.Domain.FavoriteDoctorModel
//import com.uilover.appointment.ViewModel.FirebaseViewModel
import com.uilover.appointment.databinding.ViewholderFavoriteDoctorBinding

class FavoriteDoctorAdapter(
    private val favorites: List<FavoriteDoctorModel>,
//    private val viewModel: FirebaseViewModel
) : RecyclerView.Adapter<FavoriteDoctorAdapter.ViewHolder>() {

    private var context: Context? = null

    inner class ViewHolder(val binding: ViewholderFavoriteDoctorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        context = parent.context
        val binding = ViewholderFavoriteDoctorBinding.inflate(
            LayoutInflater.from(context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val favorite = favorites[position]

        holder.binding.apply {
            nameTxt.text = favorite.name
            specialTxt.text = favorite.special
            scoreTxt.text = favorite.rating.toString()
            ratingBar.rating = favorite.rating.toFloat()
            degreeTxt.text = "Professional Doctor"

            Glide.with(holder.itemView.context)
                .load(favorite.picture)
                .apply { RequestOptions().transform(CenterCrop()) }
                .into(img)

            // Remove from favorites
//            removeFavBtn.setOnClickListener {
//                viewModel.removeFavoriteDoctor(favorite.favoriteId) { success, message ->
//                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
//                }
//            }

            // View details
            root.setOnClickListener {
                val intent = Intent(context, DetailActivity::class.java)
                val doctorModel = DoctorsModel(
                    Address = favorite.address,
                    Biography = favorite.biography,
                    Id = favorite.doctorId,
                    Name = favorite.name,
                    Picture = favorite.picture,
                    Special = favorite.special,
                    Expriense = favorite.experience,
                    Location = favorite.location,
                    Mobile = favorite.mobile,
                    Patiens = favorite.patients,
                    Rating = favorite.rating,
                    Site = favorite.site
                )
                intent.putExtra("object", doctorModel)
                context?.startActivity(intent)
            }
        }
    }

    override fun getItemCount() = favorites.size
}