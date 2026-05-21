package com.example.data

import kotlin.random.Random

object TransitSimulator {
    // List of real-world Rapid KL bus routes
    data class SimulatedRoute(
        val routeId: String,
        val shortName: String,
        val longName: String
    )

    val routes = listOf(
        SimulatedRoute("300", "Lalun 300", "LRT Ampang to KLCC / Bukit Bintang"),
        SimulatedRoute("750", "Laluan 750", "LRT Shah Alam to KL Sentral"),
        SimulatedRoute("802", "Laluan 802", "LRT Kelana Jaya to Kota Damansara"),
        SimulatedRoute("U80", "Laluan U80", "Section 2 Shah Alam to Pasar Seni"),
        SimulatedRoute("MRT-T801", "Bas T801", "MRT Kwasa Sentral to Seksyen 9 Kota Damansara")
    )

    // List of real-world KL stops/stations
    data class SimulatedStop(
        val stopId: String,
        val stopName: String,
        val lat: Double,
        val lon: Double
    )

    val stops = listOf(
        SimulatedStop("ST_KLCC", "Hentian Bas KLCC (Avenue K)", 3.1592, 101.7138),
        SimulatedStop("ST_BB", "Hentian Pavilion Bukit Bintang", 3.1481, 101.7135),
        SimulatedStop("ST_AMP", "Stesen LRT Ampang", 3.1504, 101.7601),
        SimulatedStop("ST_KLS", "Terminal Hub KL Sentral", 3.1344, 101.6861),
        SimulatedStop("ST_PS", "Terminal Bas Pasar Seni", 3.1419, 101.7001),
        SimulatedStop("ST_MID", "Perhentian Mid Valley Megamall", 3.1186, 101.6761),
        SimulatedStop("ST_MTR", "Stesen MRT Bukit Bintang", 3.1473, 101.7115)
    )

    // Keep cached animated vehicle coordinates to have them "move" dynamically over time
    private val activeVehicles = mutableListOf<VehiclePosition>()

    init {
        generateInitialVehicles()
    }

    private fun generateInitialVehicles() {
        val statuses = listOf("IN_TRANSIT_TO", "STOPPED_AT", "INCOMING_AT")
        val ids = listOf("BUS_4821", "BUS_3022", "BUS_7749", "MTR_9011", "KTB_2080")

        for (i in ids.indices) {
            val route = routes[i % routes.size]
            val currentStop = stops[i % stops.size]
            val nextStop = stops[(i + 1) % stops.size]

            val baseLat = currentStop.lat
            val baseLon = currentStop.lon

            activeVehicles.add(
                VehiclePosition(
                    vehicleId = ids[i],
                    routeId = route.routeId,
                    tripId = "TRIP_${1000 + i}",
                    latitude = baseLat,
                    longitude = baseLon,
                    bearing = Random.nextFloat() * 360f,
                    speed = Random.nextFloat() * 12.5f + 2.0f, // m/s (approx 7km/h to 50km/h)
                    currentStatus = statuses[Random.nextInt(statuses.size)],
                    stopId = nextStop.stopName,
                    timestamp = System.currentTimeMillis() / 1000
                )
            )
        }
    }

    fun getLivePositions(agency: String = "rapid-bus-kl"): List<VehiclePosition> {
        // Slightly update positions to show real-time dynamic changes
        val list = mutableListOf<VehiclePosition>()
        val statuses = listOf("IN_TRANSIT_TO", "STOPPED_AT", "INCOMING_AT")

        for (v in activeVehicles) {
            // Apply drift (walk of about 5-50 meters)
            val driftLat = (Random.nextDouble() - 0.5) * 0.0008
            val driftLon = (Random.nextDouble() - 0.5) * 0.0008

            val newLat = v.latitude + driftLat
            val newLon = v.longitude + driftLon

            val newSpeed = if (Random.nextFloat() > 0.3f) {
                Random.nextFloat() * 15f
            } else 0f // speed is 0 if stopped

            val newStatus = if (newSpeed == 0f) {
                "STOPPED_AT"
            } else {
                statuses[Random.nextInt(statuses.size)]
            }

            val updatedVehicle = v.copy(
                latitude = newLat,
                longitude = newLon,
                speed = newSpeed,
                currentStatus = newStatus,
                timestamp = System.currentTimeMillis() / 1000
            )

            list.add(updatedVehicle)
        }

        // Replace local cache so that movements are continuous
        activeVehicles.clear()
        activeVehicles.addAll(list)

        return list
    }
}
