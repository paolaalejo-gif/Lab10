package com.alejo.dispensalud.data

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface MedicamentosApi {
    @GET("medicamentos") suspend fun listar(): List<Medicamento>
    @GET("medicamentos/{id}") suspend fun obtener(@Path("id") id: Int): Medicamento
    @POST("medicamentos") suspend fun crear(@Body datos: MedicamentoInput): Medicamento
    @PUT("medicamentos/{id}") suspend fun actualizar(@Path("id") id: Int, @Body datos: MedicamentoInput): Medicamento
    @DELETE("medicamentos/{id}") suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}

object MedicamentosContainer {
    const val BASE_URL = "http://10.0.2.2:8000/"
    private val cliente = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false).build()
    val repository: MedicamentosRepository by lazy {
        val api = Retrofit.Builder().baseUrl(BASE_URL).client(cliente)
            .addConverterFactory(GsonConverterFactory.create()).build().create(MedicamentosApi::class.java)
        NetworkMedicamentosRepository(api)
    }
}
