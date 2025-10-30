package com.example.sslpinningdempapp

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MovieAdapter
    private val apiKey =  BuildConfig.TMDB_API_KEY
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        recyclerView = findViewById(R.id.folioRecyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = MovieAdapter(emptyList())
        recyclerView.adapter = adapter

        fetchMovies()
    }

    private fun fetchMovies() {
        if (!NetworkUtils.isInternetAvailable(this)) {
            Log.e("NETWORK_ERROR", "No internet connection")
            runOnUiThread {
                Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
            return
        }
        Log.d("NETWORK_TEST", "API Key = $apiKey")

        val api = RetrofitClient.create(this)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = api.getPopularMovies(apiKey)
                if (response.isSuccessful) {
                    val movies = response.body()?.results ?: emptyList()
                    // ✅ Switch to main thread before updating RecyclerView
                    withContext(Dispatchers.Main) {
                        adapter.updateMovies(movies)
                    }
                } else {
                    Log.e("API_ERROR", "Code: ${response.code()} Message: ${response.message()}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("API_Exception", "api exception")
            }
        }
    }
}