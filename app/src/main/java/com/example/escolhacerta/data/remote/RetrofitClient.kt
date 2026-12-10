package com.example.escolhacerta.data.remote

import android.util.Log
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Cria o Retrofit uma única vez (object = singleton).
 * No Logcat, filtre pela tag "EscolhaCerta" para ver a requisição e a resposta.
 */
object RetrofitClient {

    const val BASE_URL =
        "https://raw.githubusercontent.com/eliezersilva1994-eng/ahp-topsis-app/main/api/"

    private const val TAG = "EscolhaCerta-API"

    /** Escreve no Logcat: URL pedida, código HTTP, tempo e o começo do JSON recebido. */
    private val logInterceptor = Interceptor { chain ->
        val request = chain.request()
        Log.d(TAG, "--> $request")
        val inicio = System.currentTimeMillis()
        try {
            val response = chain.proceed(request)
            val ms = System.currentTimeMillis() - inicio
            Log.d(TAG, "<-- $response ($ms ms)")
            Log.d(TAG, response.peekBody(3_000L).string())
            response
        } catch (e: IOException) {
            Log.e(TAG, "<-- FALHOU: ${e.javaClass.simpleName}: ${e.message}")
            throw e
        }
    }

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val catalogApi: CatalogApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatalogApi::class.java)
    }
}
