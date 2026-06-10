package com.example.sooul.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sooul.BookingActivity
import com.example.sooul.data.local.SoulDatabase
import com.example.sooul.data.model.Therapist
import com.example.sooul.BuildConfig
import com.example.sooul.data.remote.RetrofitClient
import com.example.sooul.databinding.ActivityMainBinding
import com.example.sooul.data.model.StoryModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storyAdapter: StoryAdapter
    private lateinit var therapistAdapter: TherapistAdapter
    private lateinit var db: SoulDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            db = SoulDatabase.getDatabase(this)

            setupRecyclerViews()
            setupNavigationButtons()
            loadDataSafely()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Başlatma Hatası: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerViews() {
        // Liste başlangıçta çökme yaratmasın diye boş başlatılıyor
        storyAdapter = StoryAdapter(emptyList())
        binding.recyclerViewStories.adapter = storyAdapter

        binding.recyclerViewTherapists.layoutManager = LinearLayoutManager(this)

        therapistAdapter = TherapistAdapter(emptyList()) { selectedTherapist: Therapist ->
            try {
                val intent = Intent(this, BookingActivity::class.java).apply {
                    putExtra("THERAPIST_ID", selectedTherapist.id)
                    putExtra("THERAPIST_NAME", selectedTherapist.name)
                    putExtra("AVAILABLE_HOURS", selectedTherapist.availableHours)
                }
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Ekran açılırken hata oluştu", Toast.LENGTH_SHORT).show()
            }
        }
        binding.recyclerViewTherapists.adapter = therapistAdapter
    }

    private fun loadDataSafely() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dao = db.soulDao()
            val auth = "Bearer ${BuildConfig.SUPABASE_ANON_KEY}"

            var therapists = try {
                val response = RetrofitClient.supabaseRestApi.getTherapists(
                    apiKey = BuildConfig.SUPABASE_ANON_KEY,
                    authorization = auth
                )
                if (response.isSuccessful) {
                    val list = response.body()?.mapNotNull { element ->
                        val obj = element.asJsonObject
                        Therapist(
                            id = obj.get("id")?.asString.orEmpty(),
                            name = obj.get("name")?.asString.orEmpty(),
                            specialty = obj.get("specialty")?.asString.orEmpty(),
                            rating = runCatching { obj.get("rating")?.asDouble ?: 0.0 }.getOrDefault(0.0),
                            imageUrl = obj.get("image_url")?.asString.orEmpty(),
                            supportTips = obj.get("support_tips")?.asString ?: ""
                        )
                    }.orEmpty().filter { it.id.isNotBlank() }
                    if (list.isNotEmpty()) dao.insertAllTherapists(list)
                    list
                } else {
                    emptyList()
                }
            } catch (_: Exception) {
                emptyList()
            }

            if (therapists.isEmpty()) therapists = dao.getAllTherapists()

            val dailyStories = try {
                val response = RetrofitClient.supabaseRestApi.getDailyStories(
                    apiKey = BuildConfig.SUPABASE_ANON_KEY,
                    authorization = auth
                )
                if (response.isSuccessful) {
                    response.body()?.mapIndexed { index, element ->
                        val obj = element.asJsonObject
                        StoryModel(
                            id = index + 1,
                            title = obj.get("title")?.asString.orEmpty(),
                            message = obj.get("message")?.asString.orEmpty(),
                            backgroundColor = "#919D85"
                        )
                    }.orEmpty()
                } else emptyList()
            } catch (_: Exception) {
                emptyList()
            }

            withContext(Dispatchers.Main) {
                therapistAdapter.updateData(therapists)
                storyAdapter.updateData(dailyStories)
                if (therapists.isEmpty()) {
                    Toast.makeText(this@MainActivity, "Supabase hekim listesi alınamadı.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupNavigationButtons() {
        binding.btnMyAppointments.setOnClickListener {
            try {
                val intent = Intent(this, BookingActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Ekran açılırken hata oluştu", Toast.LENGTH_SHORT).show()
            }
        }
    }
}