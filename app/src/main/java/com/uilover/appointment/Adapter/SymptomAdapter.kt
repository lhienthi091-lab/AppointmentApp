package com.uilover.appointment.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.uilover.appointment.R

class SymptomAdapter(
    private val symptoms: List<String>,
    private val onSymptomClick: (String) -> Unit
) : RecyclerView.Adapter<SymptomAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.symptomCard)
        val text: TextView = view.findViewById(R.id.symptomText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_symptom, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val symptom = symptoms[position]
        holder.text.text = symptom
        holder.card.setOnClickListener {
            onSymptomClick(symptom)
        }
    }

    override fun getItemCount() = symptoms.size
}