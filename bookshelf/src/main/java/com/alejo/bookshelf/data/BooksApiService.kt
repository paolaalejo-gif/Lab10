package com.alejo.bookshelf.data

import com.alejo.bookshelf.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface BooksApiService {
    @GET("volumes")
    suspend fun search(@Query("q") query: String, @Query("maxResults") maxResults: Int = 12): VolumesResponse

    @GET("volumes/{id}")
    suspend fun volume(@Path("id") id: String): Volume
}

object BooksContainer {
    const val BASE_URL = "https://www.googleapis.com/books/v1/"
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
            val key = BuildConfig.BOOKS_API_KEY
            val url = if (key.isBlank()) request.url else request.url.newBuilder().addQueryParameter("key", key).build()
            chain.proceed(request.newBuilder().url(url).build())
        }.build()
    val repository: BooksRepository by lazy {
        val service = Retrofit.Builder().baseUrl(BASE_URL).client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(BooksApiService::class.java)
        NetworkBooksRepository(service)
    }
}
