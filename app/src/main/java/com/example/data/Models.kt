package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FuelPrice(
    @Json(name = "date") val date: String,
    @Json(name = "ron95") val ron95: Double,
    @Json(name = "ron97") val ron97: Double,
    @Json(name = "diesel") val diesel: Double,
    @Json(name = "diesel_euro5") val dieselEuro5: Double?
)

@JsonClass(generateAdapter = true)
data class WeatherLocation(
    @Json(name = "location_id") val locationId: String?,
    @Json(name = "location_name") val locationName: String
)

@JsonClass(generateAdapter = true)
data class WeatherForecast(
    @Json(name = "location") val location: WeatherLocation?,
    @Json(name = "date") val date: String?,
    @Json(name = "morning_forecast") val morningForecast: String?,
    @Json(name = "afternoon_forecast") val afternoonForecast: String?,
    @Json(name = "night_forecast") val nightForecast: String?,
    @Json(name = "summary_forecast") val summaryForecast: String?,
    @Json(name = "summary_when") val summaryWhen: String?,
    @Json(name = "min_temp") val minTemp: Int?,
    @Json(name = "max_temp") val maxTemp: Int?
)

@JsonClass(generateAdapter = true)
data class WeatherWarning(
    @Json(name = "title") val title: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "date") val date: String?
)

data class NewsItem(
    val title: String,
    val link: String,
    val pubDate: String,
    val source: String
)

data class VehiclePosition(
    val vehicleId: String,
    val routeId: String?,
    val tripId: String?,
    val latitude: Double,
    val longitude: Double,
    val bearing: Float?,
    val speed: Float?,
    val currentStatus: String,
    val stopId: String?,
    val timestamp: Long
)
