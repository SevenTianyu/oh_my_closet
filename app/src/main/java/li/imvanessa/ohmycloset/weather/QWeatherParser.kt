package li.imvanessa.ohmycloset.weather

import li.imvanessa.ohmycloset.domain.WeatherSnapshot
import li.imvanessa.ohmycloset.domain.WeatherSource

object QWeatherParser {
    fun parseNow(body: String): WeatherSnapshot {
        val code = body.stringValue("code")
        require(code == "200") { "QWeather 返回错误状态: $code" }

        return WeatherSnapshot(
            text = body.stringValue("text"),
            temperatureCelsius = body.stringValue("temp").toInt(),
            feelsLikeCelsius = body.stringValue("feelsLike").toIntOrNull(),
            humidity = body.stringValue("humidity").toIntOrNull(),
            windScale = body.stringValue("windScale"),
            source = WeatherSource.QWeather
        )
    }

    private fun String.stringValue(name: String): String {
        val pattern = Regex("\"$name\"\\s*:\\s*\"([^\"]*)\"")
        return requireNotNull(pattern.find(this)?.groupValues?.get(1)) {
            "QWeather 响应缺少字段: $name"
        }
    }
}
