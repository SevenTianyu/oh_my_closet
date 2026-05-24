package li.imvanessa.ohmycloset.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import li.imvanessa.ohmycloset.domain.WeatherSnapshot
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

interface WeatherClient {
    suspend fun fetchNow(
        longitude: Double,
        latitude: Double,
        apiKey: String
    ): WeatherSnapshot
}

class QWeatherClient(
    private val host: String = "https://devapi.qweather.com/v7/weather/now"
) : WeatherClient {
    override suspend fun fetchNow(
        longitude: Double,
        latitude: Double,
        apiKey: String
    ): WeatherSnapshot =
        withContext(Dispatchers.IO) {
            require(apiKey.isNotBlank()) { "缺少 QWeather API key" }
            val location = "${longitude},${latitude}".urlEncode()
            val key = apiKey.urlEncode()
            val connection = URL("$host?location=$location&key=$key").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000

            try {
                val body = if (connection.responseCode in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                }
                QWeatherParser.parseNow(body)
            } finally {
                connection.disconnect()
            }
        }

    private fun String.urlEncode(): String =
        URLEncoder.encode(this, Charsets.UTF_8.name())
}
