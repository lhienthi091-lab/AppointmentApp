package com.uilover.appointment.Adapter

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.uilover.appointment.Domain.AppointmentModel
import com.uilover.appointment.databinding.ViewholderAppointmentBinding

class AppointmentAdapter(
    private val appointments: List<AppointmentModel>,
    private val onCancelClick: (AppointmentModel) -> Unit
) : RecyclerView.Adapter<AppointmentAdapter.ViewHolder>() {

    private lateinit var context: Context

    inner class ViewHolder(val binding: ViewholderAppointmentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        context = parent.context
        val binding = ViewholderAppointmentBinding.inflate(
            LayoutInflater.from(context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val appointment = appointments[position]

        with(holder.binding) {

            doctorNameTxt.text = appointment.doctorName
            doctorSpecialTxt.text = appointment.doctorSpecial
            dateTxt.text = appointment.appointmentDate
            timeTxt.text = appointment.appointmentTime
            patientNameTxt.text = "Bệnh nhân: ${appointment.patientName}"

            // Trạng thái
            statusTxt.text = when (appointment.status) {
                "Pending" -> "Đang chờ"
                "Confirmed" -> "Đã xác nhận"
                "Completed" -> "Hoàn thành"
                "Cancelled" -> "Đã hủy"
                else -> appointment.status
            }

            // Màu trạng thái
            when (appointment.status) {
                "Pending" -> statusTxt.setTextColor(context.getColor(android.R.color.holo_orange_dark))
                "Confirmed" -> statusTxt.setTextColor(context.getColor(android.R.color.holo_green_dark))
                "Completed" -> statusTxt.setTextColor(context.getColor(android.R.color.holo_blue_dark))
                "Cancelled" -> statusTxt.setTextColor(context.getColor(android.R.color.holo_red_dark))
            }

            // Ảnh bác sĩ
            Glide.with(root.context)
                .load(appointment.doctorPicture)
                .into(doctorImg)

            // Hiện / ẩn nút hủy
            cancelBtn.visibility =
                if (appointment.status == "Pending" || appointment.status == "Confirmed")
                    View.VISIBLE
                else
                    View.GONE

            cancelBtn.setOnClickListener {
                showCancelDialog(appointment)
            }

            root.setOnClickListener {
                showDetailsDialog(appointment)
            }
        }
    }

    private fun showCancelDialog(appointment: AppointmentModel) {
        AlertDialog.Builder(context)
            .setTitle("Hủy lịch hẹn")
            .setMessage("Bạn có chắc chắn muốn hủy lịch hẹn này không?")
            .setPositiveButton("Đồng ý") { _, _ ->
                onCancelClick(appointment)
            }
            .setNegativeButton("Không", null)
            .show()
    }

    private fun showDetailsDialog(appointment: AppointmentModel) {
        val message = """
            Bác sĩ: ${appointment.doctorName}
            Chuyên khoa: ${appointment.doctorSpecial}
            Ngày khám: ${appointment.appointmentDate}
            Giờ khám: ${appointment.appointmentTime}
            Bệnh nhân: ${appointment.patientName}
            Số điện thoại: ${appointment.patientPhone}
            Ghi chú: ${appointment.notes.ifEmpty { "Không có" }}
            Trạng thái: ${
            when (appointment.status) {
                "Pending" -> "Đang chờ"
                "Confirmed" -> "Đã xác nhận"
                "Completed" -> "Hoàn thành"
                "Cancelled" -> "Đã hủy"
                else -> appointment.status
            }
        }
        """.trimIndent()

        AlertDialog.Builder(context)
            .setTitle("Chi tiết lịch hẹn")
            .setMessage(message)
            .setPositiveButton("Đóng", null)
            .show()
    }

    override fun getItemCount(): Int = appointments.size
}
