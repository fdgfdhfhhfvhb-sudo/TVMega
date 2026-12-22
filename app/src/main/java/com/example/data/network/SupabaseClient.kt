package com.example.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.example.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.QueryMap
import java.util.concurrent.TimeUnit

/**
 * Supabase PostgREST Data API client using only the public publishable key.
 * Never embeds or references a service-role key.
 */
interface SupabaseApiService {

    @GET("rest/v1/{table}")
    suspend fun getRows(
        @retrofit2.http.Path("table") table: String,
        @QueryMap params: Map<String, String> = mapOf("select" to "*"),
    ): Response<List<Map<String, Any?>>>

    @POST("rest/v1/{table}")
    suspend fun upsertRow(
        @retrofit2.http.Path("table") table: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal",
        @Header("x-tvmega-profile-id") profileId: String? = null,
        @Header("x-tvmega-owner-token") ownerTokenHash: String? = null,
        @Body body: Map<String, @JvmSuppressWildcards Any?>,
    ): Response<Unit>

    @DELETE("rest/v1/{table}")
    suspend fun deleteRows(
        @retrofit2.http.Path("table") table: String,
        @Header("x-tvmega-profile-id") profileId: String? = null,
        @Header("x-tvmega-owner-token") ownerTokenHash: String? = null,
        @QueryMap filters: Map<String, String>,
    ): Response<Unit>

    @GET("rest/v1/watchlist")
    suspend fun getWatchlist(
        @Header("x-tvmega-profile-id") profileId: String,
        @Header("x-tvmega-owner-token") ownerTokenHash: String,
        @Query("profile_id") profileFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<Map<String, Any?>>>

    @GET("rest/v1/watch_history")
    suspend fun getWatchHistory(
        @Header("x-tvmega-profile-id") profileId: String,
        @Header("x-tvmega-owner-token") ownerTokenHash: String,
        @Query("profile_id") profileFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<Map<String, Any?>>>
}

object SupabaseClient {
    val baseUrl: String
        get() = BuildConfig.SUPABASE_URL.trimEnd('/') + "/"

    val publishableKey: String
        get() = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
            else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(18, TimeUnit.SECONDS)
            .writeTimeout(18, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("apikey", publishableKey)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .build()
    }

    val api: SupabaseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseApiService::class.java)
    }
}

/**
 * Safe column-extraction helpers so the app gracefully handles Supabase schema variations
 * without throwing serialization exceptions or inventing nonexistent columns.
 */
object RowMapper {
    fun Map<String, Any?>.str(vararg keys: String): String? {
        for (k in keys) {
            val v = this[k] ?: continue
            val s = v.toString().trim()
            if (s.isNotEmpty() && !s.equals("null", ignoreCase = true)) return s
        }
        return null
    }

    fun Map<String, Any?>.bool(vararg keys: String): Boolean {
        for (k in keys) {
            when (val v = this[k]) {
                is Boolean -> return v
                is Number -> return v.toInt() != 0
                is String -> when (v.lowercase()) {
                    "true", "1", "yes" -> return true
                    "false", "0", "no" -> return false
                }
            }
        }
        return false
    }

    fun Map<String, Any?>.intVal(vararg keys: String): Int? {
        for (k in keys) {
            when (val v = this[k]) {
                is Number -> return v.toInt()
                is String -> v.toDoubleOrNull()?.toInt()?.let { return it }
            }
        }
        return null
    }

    fun Map<String, Any?>.longVal(vararg keys: String): Long? {
        for (k in keys) {
            when (val v = this[k]) {
                is Number -> return v.toLong()
                is String -> v.toDoubleOrNull()?.toLong()?.let { return it }
            }
        }
        return null
    }

    fun Map<String, Any?>.doubleVal(vararg keys: String): Double? {
        for (k in keys) {
            when (val v = this[k]) {
                is Number -> return v.toDouble()
                is String -> v.toDoubleOrNull()?.let { return it }
            }
        }
        return null
    }
}
