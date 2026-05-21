package com.example.data

import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface PublicGovApi {
    // GET https://api.data.gov.my/data-catalogue?id=fuelprice&limit=1&sort=-date
    @GET("data-catalogue")
    suspend fun getFuelPrice(
        @Query("id") id: String = "fuelprice",
        @Query("limit") limit: Int = 5,
        @Query("sort") sort: String = "-date"
    ): List<FuelPrice>

    // GET https://api.data.gov.my/weather/forecast
    @GET("weather/forecast")
    suspend fun getWeatherForecasts(): List<WeatherForecast>

    // GET https://api.data.gov.my/weather/warning
    @GET("weather/warning")
    suspend fun getWeatherWarnings(): List<WeatherWarning>
}

interface NewsRssApi {
    @GET("rss/search")
    suspend fun getNewsRss(
        @Query("q") query: String = "Malaysia",
        @Query("hl") hl: String = "ms",
        @Query("gl") gl: String = "MY",
        @Query("ceid") ceid: String = "MY:ms"
    ): ResponseBody
}

object PublicApiClient {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val govApi: PublicGovApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.data.gov.my/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(PublicGovApi::class.java)
    }

    val newsApi: NewsRssApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://news.google.com/")
            .client(okHttpClient)
            .build()
            .create(NewsRssApi::class.java)
    }

    fun parseNewsRss(xml: String): List<NewsItem> {
        val items = mutableListOf<NewsItem>()
        // Match <item>...</item>
        val itemPattern = Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL)
        val titlePattern = Regex("<title>(.*?)</title>", RegexOption.DOT_MATCHES_ALL)
        val linkPattern = Regex("<link>(.*?)</link>", RegexOption.DOT_MATCHES_ALL)
        val pubDatePattern = Regex("<pubDate>(.*?)</pubDate>", RegexOption.DOT_MATCHES_ALL)
        val sourcePattern = Regex("<source[^>]*>(.*?)</source>", RegexOption.DOT_MATCHES_ALL)

        val matches = itemPattern.findAll(xml)
        for (match in matches) {
            val itemContent = match.groupValues[1]

            var title = titlePattern.find(itemContent)?.groupValues?.get(1) ?: "Berita Malaysia"
            var link = linkPattern.find(itemContent)?.groupValues?.get(1) ?: "https://news.google.com"
            val pubDate = pubDatePattern.find(itemContent)?.groupValues?.get(1) ?: "Kini"
            val source = sourcePattern.find(itemContent)?.groupValues?.get(1) ?: "Google News"

            // Declean CDATA if present
            title = cleanCdata(title)
            link = cleanCdata(link)

            items.add(NewsItem(title, link, pubDate, source))
            if (items.size >= 12) break // Limit to top 12
        }

        return items
    }

    private fun cleanCdata(input: String): String {
        return input.replace("<![CDATA[", "").replace("]]>", "").trim()
    }
}
