package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

interface SisekarApiService {

    @GET("exec")
    suspend fun ping(
        @Query("action") action: String = "ping"
    ): PingResponse

    @GET("exec")
    suspend fun validatePin(
        @Query("action") action: String = "validate_pin",
        @Query("pin") pin: String
    ): PinValidationResponse

    @POST("exec")
    suspend fun submitSurvey(
        @Body request: SurveySubmissionRequest
    ): SurveySubmissionResponse

    companion object {
        const val BASE_URL =
            "https://script.google.com/macros/s/AKfycbytE3xOfvIpYhQRA5-53sbE1e4WiiBMZq1DHl29ZYsjXMy7DUOfvnttwWIkt8Bm8wigww/"

        private val ALLOWED_HOSTS = setOf(
            "script.google.com",
            "script.googleusercontent.com"
        )

        fun create(): SisekarApiService {
            val logging = HttpLoggingInterceptor { message ->
                if (BuildConfig.DEBUG) {
                    val redacted = message.replace(Regex("pin=\\d+"), "pin=***")
                    android.util.Log.d("SISEKAR_HTTP", redacted)
                }
            }.apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(35, TimeUnit.SECONDS)
                .writeTimeout(25, TimeUnit.SECONDS)
                .connectionSpecs(listOf(ConnectionSpec.RESTRICTED_TLS, ConnectionSpec.MODERN_TLS))
                .followRedirects(true)
                .followSslRedirects(true)
                .addInterceptor { chain ->
                    val original = chain.request()
                    val url = original.url
                    if (!url.isHttps || url.host.lowercase() !in ALLOWED_HOSTS) {
                        throw IOException("Koneksi ditolak: host atau protokol tidak tepercaya.")
                    }
                    val request = original.newBuilder()
                        .header("Accept", "application/json")
                        .build()
                    val response = chain.proceed(request)
                    val finalUrl = response.request.url
                    if (!finalUrl.isHttps || finalUrl.host.lowercase() !in ALLOWED_HOSTS) {
                        response.close()
                        throw IOException("Pengalihan jaringan mencurigakan diblokir.")
                    }
                    response
                }
                .addInterceptor(logging)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(SisekarApiService::class.java)
        }
    }
}
