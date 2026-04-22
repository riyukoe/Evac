package algorithms

import kotlin.math.*

object Heuristic {

    // Haversine formula — straight line distance between two coordinates
    fun haversine(from: Node, to: Node): Double {
        val earthRadius = 6371000.0 // meters

        val dLat = Math.toRadians(to.lat - from.lat)
        val dLng = Math.toRadians(to.lng - from.lng)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(from.lat)) *
                cos(Math.toRadians(to.lat)) *
                sin(dLng / 2).pow(2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c
    }
}