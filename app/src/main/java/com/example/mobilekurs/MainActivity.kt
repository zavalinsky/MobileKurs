package com.example.mobilekurs

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val API_NINJAS_KEY = "p9tur4PcNN7EhwhFbjZXJGNzjdyS3baSwbQ98uBI"

    private lateinit var adapter: WeatherAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var cityAutoComplete: AutoCompleteTextView
    private var searchJob: Job? = null
    private var isSelectingFromList = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cityAutoComplete = findViewById(R.id.cityAutoComplete)
        val addButton = findViewById<Button>(R.id.addButton)
        progressBar = findViewById(R.id.progressBar)
        val recyclerView = findViewById<RecyclerView>(R.id.weatherRecyclerView)

        adapter = WeatherAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val suggestionAdapter = ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line)
        cityAutoComplete.setAdapter(suggestionAdapter)
        cityAutoComplete.threshold = 1

        cityAutoComplete.setOnItemClickListener { _, _, _, _ ->
            isSelectingFromList = true
        }

        cityAutoComplete.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isSelectingFromList) {
                    isSelectingFromList = false
                    return
                }
                val query = s.toString().trim()
                if (query.length >= 2) {
                    performSearch(query, suggestionAdapter)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        addButton.setOnClickListener {
            val cityName = cityAutoComplete.text.toString().trim()
            if (cityName.isNotEmpty()) {
                fetchWeather(cityName)
                cityAutoComplete.text.clear()
            } else {
                Toast.makeText(this, "Введите название города", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performSearch(query: String, suggestionAdapter: ArrayAdapter<String>) {
        searchJob?.cancel()
        searchJob = lifecycleScope.launch {
            delay(500)
            try {
                val cities = RetrofitClient.apiNinjasService.getCityCoordinates(query, API_NINJAS_KEY)
                val cityNames = cities.map { "${it.name}, ${it.country}" }
                
                suggestionAdapter.clear()
                suggestionAdapter.addAll(cityNames)
                suggestionAdapter.notifyDataSetChanged()
                
                if (cityNames.isNotEmpty() && cityAutoComplete.hasFocus()) {
                    cityAutoComplete.showDropDown()
                }
            } catch (e: Exception) {
            }
        }
    }

    private fun fetchWeather(cityName: String) {
        val queryName = cityName.split(",")[0].trim()
        
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            try {
                val cities = RetrofitClient.apiNinjasService.getCityCoordinates(queryName, API_NINJAS_KEY)
                
                if (cities.isNotEmpty()) {
                    val city = if (cityName.contains(",")) {
                        val parts = cityName.split(",").map { it.trim() }
                        cities.find { it.name.equals(parts[0], ignoreCase = true) && (parts.size < 2 || it.country.equals(parts[1], ignoreCase = true)) } ?: cities[0]
                    } else {
                        cities[0]
                    }

                    val weather = RetrofitClient.openMeteoService.getForecast(city.latitude, city.longitude)
                    
                    val currentTemp = weather.hourly?.temperatures?.firstOrNull() ?: "Н/Д"
                    val info = WeatherInfo(
                        cityName = "${city.name}, ${city.country}",
                        temperature = "${currentTemp}°C",
                        details = "Широта: ${String.format("%.2f", city.latitude)}, Долгота: ${String.format("%.2f", city.longitude)}"
                    )
                    
                    adapter.addWeather(info)
                } else {
                    Toast.makeText(this@MainActivity, "Город не найден", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }
}
