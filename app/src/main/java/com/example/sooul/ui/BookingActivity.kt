package com.example.sooul

import android.app.DatePickerDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sooul.data.local.SoulDatabase
import com.example.sooul.data.model.Appointment
import com.example.sooul.data.remote.RetrofitClient
import com.example.sooul.data.repository.AppointmentRepository
import com.example.sooul.databinding.ActivityBookingBinding
import com.example.sooul.utils.ApiResult
import com.example.sooul.utils.SessionManager
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import java.util.Calendar

class BookingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingBinding
    private lateinit var appointmentRepository: AppointmentRepository
    private lateinit var sessionManager: SessionManager
    private var selectedTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val dao = SoulDatabase.getDatabase(this).soulDao()
        appointmentRepository = AppointmentRepository(dao, RetrofitClient.supabaseRestApi)
        sessionManager = SessionManager(this)

        val therapistId = intent.getStringExtra("THERAPIST_ID") ?: ""
        val therapistName = intent.getStringExtra("THERAPIST_NAME") ?: "Uzman"
        val availableHoursRaw = intent.getStringExtra("AVAILABLE_HOURS") ?: "09:00,11:00,14:00,16:00"

        binding.txtTargetTherapistName.text = String.format("%s ile Seans", therapistName)

        binding.etBookingDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(this, { _, year, month, dayOfMonth ->
                val formattedDate = String.format("%02d.%02d.%d", dayOfMonth, month + 1, year)
                binding.etBookingDate.setText(formattedDate)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
            datePickerDialog.show()
        }

        val hoursList = availableHoursRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }
        binding.chipGroupHours.removeAllViews()
        for (hour in hoursList) {
            val chip = Chip(this).apply {
                text = hour
                isCheckable = true
                setChipBackgroundColorResource(android.R.color.darker_gray)
                setTextColor(androidx.core.content.ContextCompat.getColor(context, android.R.color.white))
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedTime = hour
                        setChipBackgroundColorResource(android.R.color.holo_green_dark)
                    } else {
                        setChipBackgroundColorResource(android.R.color.darker_gray)
                    }
                }
            }
            binding.chipGroupHours.addView(chip)
        }

        binding.btnConfirmBooking.setOnClickListener {
            val dateInput = binding.etBookingDate.text.toString().trim()
            val selectedFormat = if (binding.rbOnline.isChecked) "Online Görüşme" else "Yüz Yüze Görüşme"

            if (therapistId.isBlank()) {
                Toast.makeText(this, "Uzman ID alınamadı. Lütfen hekimi tekrar seçin.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (dateInput.isEmpty()) {
                Toast.makeText(this, "Lütfen bir tarih seçin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedTime.isEmpty()) {
                Toast.makeText(this, "Lütfen müsait saatlerden birini seçin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newAppointment = Appointment(
                therapistId = therapistId,
                therapistName = therapistName,
                date = dateInput,
                time = selectedTime,
                format = selectedFormat,
                isSynced = false
            )

            binding.btnConfirmBooking.isEnabled = false
            lifecycleScope.launch {
                val result = appointmentRepository.createAppointment(
                    localAppointment = newAppointment,
                    supabaseUserId = sessionManager.userId,
                    accessToken = sessionManager.accessToken
                )
                binding.btnConfirmBooking.isEnabled = true
                when (result) {
                    is ApiResult.Success -> {
                        Toast.makeText(this@BookingActivity, "Randevu Supabase'e kaydedildi.", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    is ApiResult.Error -> {
                        Toast.makeText(this@BookingActivity, result.message, Toast.LENGTH_LONG).show()
                        if (!isNetworkAvailable()) finish()
                    }
                    ApiResult.Loading -> Unit
                }
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val nw = connectivityManager.activeNetwork ?: return false
        val actNw = connectivityManager.getNetworkCapabilities(nw) ?: return false
        return actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }
}
