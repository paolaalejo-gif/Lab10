package com.alejo.lab10.data
import retrofit2.Response
import retrofit2.http.*
interface SerieApiService {
    @GET("serie") suspend fun selectSeries(): List<SerieModel>
    @GET("serie/{id}") suspend fun selectSerie(@Path("id") id: Int): SerieModel
    @POST("serie") suspend fun insertSerie(@Body serie: SerieModel): SerieModel
    @PUT("serie/{id}") suspend fun updateSerie(@Path("id") id: Int, @Body serie: SerieModel): SerieModel
    @DELETE("serie/{id}") suspend fun deleteSerie(@Path("id") id: Int): Response<Unit>
}
