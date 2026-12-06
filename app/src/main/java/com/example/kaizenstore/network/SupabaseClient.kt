package com.example.kaizenstore.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseClient {

    private const val BASE_URL =
        "https://hwqpkkphfiziorevdjjv.supabase.co/rest/v1/"

    private const val API_KEY = "sb_publishable_hWrrvCIevoxQNxhZUG_XbQ_rBl8f3u_"

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("apikey", API_KEY)
                .addHeader("Content-Type", "application/json")
                .build()

            chain.proceed(request)
        }
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val requestsApi: RequestsApi =
        retrofit.create(RequestsApi::class.java)
}