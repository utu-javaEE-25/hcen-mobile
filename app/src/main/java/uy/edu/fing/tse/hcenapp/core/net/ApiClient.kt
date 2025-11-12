package uy.edu.fing.tse.hcenapp.core.net

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import uy.edu.fing.tse.hcenapp.BuildConfig
import uy.edu.fing.tse.hcenapp.auth.TokenStore
import java.util.concurrent.TimeUnit

/**
 * ApiClient — Retrofit + OkHttp con inyección de Authorization: Bearer <token>.
 * Se usará para historial de accesos, notificaciones, documento HC, políticas, etc.
 */
object ApiClient {

    private const val TIMEOUT_SECONDS = 30L

    private fun authInterceptor(context: Context) = Interceptor { chain ->
        val original = chain.request()
        val token = TokenStore(context).getAccessToken()
        val builder: Request.Builder = original.newBuilder()
            .header("Accept", "application/json")

        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        chain.proceed(builder.build())
    }

    private fun loggingInterceptor(): Interceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.BASIC
        }

    private fun okHttp(context: Context): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor(context))
            .addInterceptor(loggingInterceptor())
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

    fun retrofit(context: Context): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.HCEN_BASE_URL)
            .client(okHttp(context))
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

    /** Helper genérico para crear servicios API: ApiClient.create(context, MyService::class.java) */
    fun <T> create(context: Context, service: Class<T>): T =
        retrofit(context).create(service)
}
