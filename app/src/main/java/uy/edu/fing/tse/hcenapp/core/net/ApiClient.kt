package uy.edu.fing.tse.hcenapp.core.net

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import uy.edu.fing.tse.hcenapp.BuildConfig
import uy.edu.fing.tse.hcenapp.auth.TokenStore
import java.util.concurrent.TimeUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * ApiClient — Retrofit + OkHttp con:
 * - Base URL del backend HCEN (Elastic Cloud)
 * - Authorization: Bearer <token>
 * - Logging HTTP (BODY en debug)
 * - Timeouts razonables
 */
object ApiClient {

    private const val TIMEOUT_SECONDS = 30L

    /**
     * Interceptor de autorización.
     * Agrega:
     *   Accept: application/json
     *   Authorization: Bearer <token>
     */
    private fun authInterceptor(context: Context) = Interceptor { chain ->
        val original = chain.request()
        val token = TokenStore(context).getAccessToken()

        val newReq: Request.Builder = original.newBuilder()
            .header("Accept", "application/json")

        if (!token.isNullOrBlank()) {
            newReq.header("Authorization", "Bearer $token")
        }

        chain.proceed(newReq.build())
    }

    /**
     * Interceptor de logging.
     * Solo BODY en debug. En release → BASIC.
     */
    private fun loggingInterceptor(): Interceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.BASIC
        }

    /**
     * Cliente OkHttp configurado para HCEN.
     */
    private fun okHttp(context: Context): OkHttpClient =
        OkHttpClient.Builder()
            // Logging PRIMERO → así loguea headers agregados por authInterceptor
            .addInterceptor(loggingInterceptor())
            // Autorización
            .addInterceptor(authInterceptor(context))
            // Timeouts razonables
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

    /**
     * Moshi para Kotlin data classes (necesario para DTOs del backend).
     */
    private fun moshi(): Moshi =
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

    /**
     * Retrofit configurado para el backend HCEN.
     *
     * BuildConfig.HCEN_BASE_URL debe contener SIEMPRE:
     *   https://hcenuy.web.elasticloud.uy/Laboratorio/api/
     * (terminando en "/")
     */
    fun retrofit(context: Context): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.HCEN_BASE_URL)
            .client(okHttp(context))
            .addConverterFactory(MoshiConverterFactory.create(moshi()))
            .build()

    /**
     * Helper para crear interfaces API.
     */
    fun <T> create(context: Context, service: Class<T>): T =
        retrofit(context).create(service)
}
