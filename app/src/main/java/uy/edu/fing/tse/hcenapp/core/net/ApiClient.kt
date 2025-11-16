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

/**
 * ApiClient — Retrofit + OkHttp con:
 * - Authorization: Bearer <token>
 * - Logging HTTP (BODY en debug)
 * - Timeouts razonables
 */
object ApiClient {

    private const val TIMEOUT_SECONDS = 30L

    /** Interceptor de autorización */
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

    /** Interceptor de logging HTTP */
    private fun loggingInterceptor(): Interceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.BASIC
        }

    /** Cliente OkHttp ya configurado */
    private fun okHttp(context: Context): OkHttpClient =
        OkHttpClient.Builder()
            // Logging PRIMERO → así loguea headers agregados después
            .addInterceptor(loggingInterceptor())

            // Luego authInterceptor → agrega Authorization y Accept
            .addInterceptor(authInterceptor(context))

            // Timeouts
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

    /** Retrofit configurado */
    fun retrofit(context: Context): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.HCEN_BASE_URL)
            .client(okHttp(context))
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

    /** Helper para crear servicios API */
    fun <T> create(context: Context, service: Class<T>): T =
        retrofit(context).create(service)
}
