package com.uilover.appointment.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.uilover.appointment.Domain.AppointmentModel
import com.uilover.appointment.databinding.ItemRecentAppointmentBinding

class RecentAppointmentAdapter(
    private val appointments: List<AppointmentModel>
) : RecyclerView.Adapter<RecentAppointmentAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemRecentAppointmentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentAppointmentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val appointment = appointments[position]

        holder.binding.apply {
            doctorNameTxt.text = appointment.doctorName
            specialtyTxt.text = appointment.doctorSpecial
            dateTxt.text = appointment.appointmentDate
            timeTxt.text = appointment.appointmentTime
            statusTxt.text = appointment.status

            // Set status color
            when (appointment.status) {
                "Pending" -> {
                    statusTxt.setTextColor(root.context.getColor(android.R.color.holo_orange_dark))
                }
                "Confirmed" -> {
                    statusTxt.setTextColor(root.context.getColor(android.R.color.holo_green_dark))
                }
                "Completed" -> {
                    statusTxt.setTextColor(root.context.getColor(android.R.color.holo_blue_dark))
                }
                "Cancelled" -> {
                    statusTxt.setTextColor(root.context.getColor(android.R.color.holo_red_dark))
                }
            }

            // Load doctor image
            Glide.with(root.context)
                .load(appointment.doctorPicture)
                .into(doctorImg)
        }
    }

    override fun getItemCount() = appointments.size
}