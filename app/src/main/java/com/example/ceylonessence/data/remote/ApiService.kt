package com.example.ceylonessence.data.remote

import com.example.ceylonessence.data.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface ApiService {
    // --- Auth ---
    @POST("api/login") suspend fun login(@Body body: LoginReq): LoginRes
    @POST("api/register") suspend fun register(@Body body: RegisterReq): LoginRes
    @GET("api/me") suspend fun me(): User
    @POST("api/logout") suspend fun logout(): Map<String, String>

    // --- Products (admin) ---
    @GET("api/v1/products") suspend fun getProducts(): ProductListRes
    @GET("api/v1/products/{id}") suspend fun getProduct(@Path("id") id: String): ProductDto

    // --- Home (public) ---
    // ✅ your route is /api/top-sellers
    @GET("api/top-sellers")
    suspend fun getTopSellers(): TopSellersRes
}

object ApiClient {
    fun create(baseUrl: String, tokenProvider: () -> String?): ApiService {
        val log = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder()
            .addInterceptor(log)
            .addInterceptor { chain ->
                val b = chain.request().newBuilder().addHeader("Accept", "application/json")
                tokenProvider()?.let { b.addHeader("Authorization", "Bearer $it") }
                chain.proceed(b.build())
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl) // e.g. "https://your-domain.com/"
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
