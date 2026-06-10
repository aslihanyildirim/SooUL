package com.example.sooul.data.remote

import com.example.sooul.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val client = OkHttpClient.Builder()
        .build()

    val soulApiService: SoulApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.SOOUL_API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SoulApiService::class.java)
    }

    val supabaseRestApi: SupabaseRestApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.SOOUL_API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseRestApi::class.java)
    }
}
