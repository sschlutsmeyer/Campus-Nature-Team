package com.example.campusexplorer.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class CampusWeather(
    val tempF: Int,
    val windMph: Int,
    val condition: String,
    val spottingTip: String
)

object WeatherRepository {
    // CSU Channel Islands coordinates (Camarillo, CA)
    private const val CAMPUS_LAT = 34.1620
    private const val CAMPUS_LON = -119.0434

    suspend fun fetchCampusWeather(): CampusWeather = withContext(Dispatchers.IO) {
        val endpoint =
            "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=$CAMPUS_LAT&longitude=$CAMPUS_LON" +
                    "&current=temperature_2m,weather_code,wind_speed_10m" +
                    "&temperature_unit=fahrenheit&wind_speed_unit=mph"

        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 5000
        }

        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("Weather request failed with HTTP ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val current = JSONObject(body).getJSONObject("current")

            val tempF = current.getDouble("temperature_2m").roundToInt()
            val windMph = current.getDouble("wind_speed_10m").roundToInt()
            val code = current.getInt("weather_code")

            val (condition, tip) = interpretForSpotting(code, tempF, windMph)
            CampusWeather(
                tempF = tempF,
                windMph = windMph,
                condition = condition,
                spottingTip = tip
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun interpretForSpotting(code: Int, tempF: Int, windMph: Int): Pair<String, String> {
        val condition = when (code) {
            0 -> "Clear"
            1, 2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy"
            in 51..67 -> "Rainy"
            in 80..82 -> "Showers"
            in 95..99 -> "Thunderstorms"
            else -> "Mild"
        }

        val tip = when {
            code in 51..67 || code in 80..82 ->
                "Damp trails bring out snails, amphibians, and clear tracks in soft soil."
            code in 95..99 ->
                "Stormy conditions — hold off on open-trail spotting until skies clear."
            windMph >= 15 ->
                "Breezy today — watch for soaring hawks overhead and songbirds in sheltered trees."
            tempF >= 78 ->
                "Warm and active — look for basking lizards on sunny rocks and pollinators near blooms."
            tempF <= 58 ->
                "Cool air — great window for active morning birds, rabbits, and deer near campus edges."
            else ->
                "Prime spotting weather across campus trails for birds, butterflies, and native flora."
        }

        return condition to tip
    }
}