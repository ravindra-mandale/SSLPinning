package com.example.sslpinningdempapp

import android.content.Context
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://api.themoviedb.org/3/"
    private const val HOSTNAME = "api.themoviedb.org"

    fun create(context: Context): MovieApi {
        // ✅ Replace with the real certificate pin for api.themoviedb.org
//        val certificatePinner = CertificatePinner.Builder()
//            .add(HOSTNAME,   "sha256/AbCdEfGhIjKlMnOpQrStUvWxYz1234567890abcdefghi=",
//                "sha256/JklMnOpQrStUvWxYzAbCdEfGhIjKlMnOpQrStUvWxYz0=")
//            .build()

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            //.certificatePinner(certificatePinner)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()

        return retrofit.create(MovieApi::class.java)
    }
}