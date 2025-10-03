package com.oziapps.gpsmapcameraapplication

import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
data class WeatherResponse(
    val main: Main,
    val wind: Wind,
    val weather: List<Weather>
)

data class Main(
    val temp: Double,
    val humidity: Int,
    val pressure: Int
)

data class Wind(
    val speed: Double
)

data class Weather(
    val description: String
)

data class ElevationResponse(
    val results: List<ElevationResult>
)

data class ElevationResult(
    val elevation: Double
)

fun main() {
    val latitude = 33.626057
    val longitude = 73.071442
    val apiKey = "460e52bf1c4593ea00b1bbc5dbf99311" //  OpenWeatherMap API key

    println(getWeatherData(latitude, longitude, apiKey))
}

fun getWeatherData(latitude: Double, longitude: Double, apiKey: String): String? {
    val client = OkHttpClient()

    // Get weather data from OpenWeatherMap API
    val weatherUrl = "https://api.openweathermap.org/data/2.5/weather?lat=$latitude&lon=$longitude&units=metric&appid=$apiKey"
    val weatherRequest = Request.Builder().url(weatherUrl).build()

    // Get altitude data from Open Elevation API
    val elevationUrl = "https://api.open-elevation.com/api/v1/lookup?locations=$latitude,$longitude"
    val elevationRequest = Request.Builder().url(elevationUrl).build()

    return try {
        // Fetch weather data
        val weatherResponse = client.newCall(weatherRequest).execute()
        val weatherData = weatherResponse.body?.string()

        // Fetch elevation data
        val elevationResponse = client.newCall(elevationRequest).execute()
        val elevationData = elevationResponse.body?.string()

        if (weatherData != null && elevationData != null) {
            // Parse weather data using Gson
            val gson = Gson()
            val weatherResponseObj = gson.fromJson(weatherData, WeatherResponse::class.java)

            // Parse elevation data using Gson
            val elevationResponseObj = gson.fromJson(elevationData, ElevationResponse::class.java)
            val altitude = elevationResponseObj.results[0].elevation

            // Extract weather details
            val temperature = weatherResponseObj.main.temp
            val humidity = weatherResponseObj.main.humidity
            val pressure = weatherResponseObj.main.pressure
            val windSpeed = weatherResponseObj.wind.speed
            val condition = weatherResponseObj.weather[0].description

            // Return the formatted weather and altitude data
            """
            Location Data:
            Latitude: $latitude
            Longitude: $longitude
            Altitude: $altitude meters
            
            Weather Data:
            Temperature: $temperature°C
            Condition: $condition
            Humidity: $humidity%
            Wind Speed: $windSpeed m/s
            Pressure: $pressure hPa
            """.trimIndent()
        } else {
            "Failed to retrieve weather or elevation data."
        }
    } catch (e: Exception) {
        e.printStackTrace()
        "Error occurred: ${e.message}" }
}
