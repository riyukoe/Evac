package algorithms

data class HazardReport(
    val hazardLabel: String,
    val weightMultiplier: Double,
    val nodeId: Long // where on the route the hazard was reported
)

class HazardDecisionModel(
    private val thresholdP: Double = 15.0 // reroute trigger threshold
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
    fun getHazardousNodes(): Set<Long> {
        return _reports.map { it.nodeId }.toSet()
    }

    // Penalty progress as percentage (for UI display)
    fun penaltyProgress(): Float {
        return (_totalPenalty / thresholdP).toFloat().coerceIn(0f, 1f)
    }
}