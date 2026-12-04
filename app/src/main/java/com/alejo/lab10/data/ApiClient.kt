package com.alejo.lab10.data
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object ApiClient {
    const val BASE_URL = "http://10.0.2.2:8000/"
    private val retrofit by lazy {
        Retrofit.Builder().baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()).build()
    }
    val series: SerieApiService by lazy { retrofit.create(SerieApiService::class.java) }
}
