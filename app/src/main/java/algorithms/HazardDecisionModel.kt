package algorithms

data class HazardReport(
    val hazardLabel: String,
    val weightMultiplier: Double,
    val nodeId: Long, // where on the route the hazard was reported
    val lat: Double,
    val lng: Double
)

class HazardDecisionModel(
    private val thresholdP: Double = 15.0, // reroute trigger threshold
    private val avoidanceRadius: Double = 75.0 // meters radius to avoid
) {


    private val _reports = mutableListOf<HazardReport>()
    private var _totalPenalty = 0.0

    val totalPenalty get() = _totalPenalty
    val reports get() = _reports.toList()
    val threshold get() = thresholdP

    // Returns true if reroute is needed
    fun addHazard(report: HazardReport): Boolean {
        _reports.add(report)
        _totalPenalty = (_totalPenalty + report.weightMultiplier)
            .coerceAtMost(thresholdP) // Makes sure the value doesn't exceed the threshold
        return shouldReroute()
    }

    fun shouldReroute(): Boolean {
        return _totalPenalty >= thresholdP
    }

    // Call after reroute to reset counter
    fun reset() {
        _reports.clear()
        _totalPenalty = 0.0
    }

    // Get all reported node IDs to avoid in new route
    fun getHazardousNodes(graph : Graph): Set<Long> {
        val hazardousNodes = mutableSetOf<Long>()

        // filter the nodes within the avoidance radius
        _reports.forEach { report ->
            graph.nodes.values
                .filter { node ->
                    Heuristic.haversine(
                        node,
                        Node(0L, report.lat, report.lng)
                    ) < avoidanceRadius // avoid all nodes within 75 meters
                }
                .forEach { hazardousNodes.add(it.id) }
        }
        return hazardousNodes
    }

    // Penalty progress as percentage (for UI display)
    fun penaltyProgress(): Float {
        return (_totalPenalty / thresholdP).toFloat().coerceIn(0f, 1f)
    }
}