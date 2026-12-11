package com.example.myapplication.network

import com.example.myapplication.BuildConfig
import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object Sesion {
    var token: String? = null
    var usuarioId: Long? = null
}

object RetrofitClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val token = Sesion.token
            val request = if (token != null) {
                chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            } else chain.request()
            chain.proceed(request)
        }
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

fun mensajeDeError(e: Exception): String = when (e) {
    is HttpException -> {
        val msg = runCatching {
            JSONObject(e.response()?.errorBody()?.string() ?: "").getString("message")
        }.getOrNull()
        when {
            msg != null -> msg
            e.code() == 401 || e.code() == 403 -> "Sesión expirada, vuelve a iniciar sesión"
            else -> "Error del servidor (${e.code()})"
        }
    }
    is IOException -> "No se pudo conectar con el servidor. ¿Está corriendo el backend?"
    else -> e.message ?: "Error inesperado"
}
