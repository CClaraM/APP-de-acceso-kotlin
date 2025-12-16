package com.dcl.accessapp.data.remote

import android.content.Context
import android.util.Log
import com.dcl.accessapp.data.remote.api.ApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private var BASE_URL = "http://127.0.0.1:4000/"
    private var retrofit: Retrofit? = null
    private var api: ApiService? = null

    // Context global seguro para el AuthInterceptor
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun buildRetrofit() {

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val clientBuilder = OkHttpClient.Builder()
            .addInterceptor(logging)

        // Agregar AuthInterceptor solo si ya tenemos contexto
        appContext?.let {
            clientBuilder.addInterceptor(AuthInterceptor(it))
        }

        val client = clientBuilder.build()

        retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()

        Log.d("RETROFIT", "Base URL usada: $BASE_URL")

        api = retrofit!!.create(ApiService::class.java)
    }

    // Cambiar IP y reconstruir Retrofit (flujo original tuyo)
    fun updateBaseUrl(server: String, port: String) {
        BASE_URL = "http://$server:$port/"
        Log.d("RETROFIT", "Actualizando Base URL: $BASE_URL")
        buildRetrofit()
    }

    init {
        buildRetrofit()
    }

    fun getApi(): ApiService {
        if (api == null) buildRetrofit()
        return api!!
    }
}