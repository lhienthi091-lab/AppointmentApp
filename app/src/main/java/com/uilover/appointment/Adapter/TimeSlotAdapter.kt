package com.uilover.appointment.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.uilover.appointment.R

class TimeSlotAdapter(
    private val timeSlots: List<String>,
    private val onTimeSelected: (String) -> Unit
) : RecyclerView.Adapter<TimeSlotAdapter.ViewHolder>() {

    private var selectedPosition = -1

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: CardView = view.findViewById(R.id.timeSlotCard)
        val timeText: TextView = view.findViewById(R.id.timeText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_time_slot, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val time = timeSlots[position]
        holder.timeText.text = time

        val isSelected = position == selectedPosition
        holder.cardView.setCardBackgroundColor(
            if (isSelected)
                ContextCompat.getColor(holder.itemView.context, R.color.purple)
            else
                ContextCompat.getColor(holder.itemView.context, R.color.white)
        )
        holder.timeText.setTextColor(
            if (isSelected)
                ContextCompat.getColor(holder.itemView.context, R.color.white)
            else
                ContextCompat.getColor(holder.itemView.context, R.color.black)
        )

        holder.cardView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
            onTimeSelected(time)
        }
    }

    override fun getItemCount() = timeSlots.size
}