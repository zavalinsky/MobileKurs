package com.example.mobilekurs

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class WeatherInfo(val cityName: String, val temperature: String, val details: String)

class WeatherAdapter : RecyclerView.Adapter<WeatherAdapter.WeatherViewHolder>() {

    private val items = mutableListOf<WeatherInfo>()

    fun addWeather(info: WeatherInfo) {
        items.add(0, info)
        notifyItemInserted(0)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeatherViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_weather, parent, false)
        return WeatherViewHolder(view)
    }

    override fun onBindViewHolder(holder: WeatherViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    class WeatherViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cityName: TextView = itemView.findViewById(R.id.cityNameTextView)
        private val temperature: TextView = itemView.findViewById(R.id.temperatureTextView)
        private val details: TextView = itemView.findViewById(R.id.detailsTextView)

        fun bind(info: WeatherInfo) {
            cityName.text = info.cityName
            temperature.text = info.temperature
            details.text = info.details
        }
    }
}
