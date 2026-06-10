package com.example.sooul.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sooul.data.model.Therapist
import com.example.sooul.databinding.ItemTherapistBinding

class TherapistAdapter(
    private var therapistList: List<Therapist>,
    private val onTherapistClick: (Therapist) -> Unit
) : RecyclerView.Adapter<TherapistAdapter.TherapistViewHolder>() {

    class TherapistViewHolder(val binding: ItemTherapistBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TherapistViewHolder {
        val binding = ItemTherapistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TherapistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TherapistViewHolder, position: Int) {
        val therapist = therapistList[position]

        holder.binding.txtTherapistName.text = therapist.name
        holder.binding.txtTherapistSpecialty.text = "${therapist.specialty} • Seansım"

        // DÜZENLEME: Sabit tarihi dinamik duruma çevirdik ve fonksiyon hatasını giderdik
        if (therapist.isBooked && !therapist.appointmentDate.isNullOrEmpty()) {
            holder.binding.txtAppointmentDate.text = "🗓️ Aktif Randevu: ${therapist.appointmentDate}"
        } else {
            // ÇÖZÜM: getHoursList() yerine doğrudan split kullanarak string'i burada parçalıyoruz
            val hoursList = if (therapist.availableHours.isEmpty()) emptyList() else therapist.availableHours.split(",")
            val firstHour = hoursList.firstOrNull() ?: "09:00"
            holder.binding.txtAppointmentDate.text = "⏱️ İlk Müsait Saat: Bugünü Seçin • $firstHour"
        }

        Glide.with(holder.itemView.context)
            .load(therapist.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.binding.imgTherapist)

        holder.itemView.setOnClickListener {
            onTherapistClick(therapist)
        }

        holder.binding.btnCardAction.setOnClickListener {
            onTherapistClick(therapist)
        }
    }

    override fun getItemCount(): Int = therapistList.size

    fun updateData(newList: List<Therapist>) {
        this.therapistList = newList
        notifyDataSetChanged()
    }
}