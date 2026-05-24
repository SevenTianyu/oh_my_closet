package li.imvanessa.ohmycloset.weather

import li.imvanessa.ohmycloset.domain.WeatherSource
import org.junit.Assert.assertEquals
import org.junit.Test

class QWeatherParserTest {
    @Test
    fun parsesRealtimeWeatherSnapshot() {
        val snapshot = QWeatherParser.parseNow(
            """
            {
              "code": "200",
              "now": {
                "temp": "21",
                "feelsLike": "20",
                "text": "多云",
                "windScale": "3",
                "humidity": "66"
              }
            }
            """.trimIndent()
        )

        assertEquals("多云", snapshot.text)
        assertEquals(21, snapshot.temperatureCelsius)
        assertEquals(20, snapshot.feelsLikeCelsius)
        assertEquals("3", snapshot.windScale)
        assertEquals(66, snapshot.humidity)
        assertEquals(WeatherSource.QWeather, snapshot.source)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsProviderErrors() {
        QWeatherParser.parseNow("""{"code":"401","now":{}}""")
    }
}
