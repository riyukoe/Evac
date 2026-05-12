package algorithms

import android.content.Context
import org.json.JSONObject

object GraphBuilder {

    // Highway type weights — lower = more preferred
    private val highwayWeights = mapOf(
        // Vehicle roads
        "motorway"          to 5.0, // dangerous for walking
        "motorway_link"     to 5.0,
        "trunk"             to 4.0,
        "trunk_link"        to 4.0,
        "primary"           to 2.0,
        "primary_link"      to 2.0,
        "secondary"         to 1.8,
        "secondary_link"    to 1.8,
        "tertiary"          to 1.6,
        "tertiary_link"     to 1.6,
        "residential"       to 1.4,
        "living_street"     to 1.2, // very slow street, safe for walking
        "service"           to 1.5,
        "unclassified"      to 1.6,
        "busway"            to 3.0,
        "track"             to 2.0,

        // Pedestrian friendly — most preferred for walking
        "footway"           to 1.0, // best for walking
        "pedestrian"        to 1.0,
        "path"              to 1.1,
        "cycleway"          to 1.2,
        "steps"             to 1.3,
        "corridor"          to 1.0,
    )

    // Roads to completely exclude from graph
    private val excludedHighways = setOf(
        "construction",
        "proposed",
        "raceway",
        "elevator",
        "bus_stop",
        "platform",
        "rest_area",
        "service",
        "busway",
        "corridor",
        "track",
        "steps"
    )

    fun buildFromAssets(context: Context, fileName: String): Graph {
        val graph = Graph()

        // Read JSON from assets folder
        val jsonString = context.assets.open(fileName)
            .bufferedReader()
            .use { it.readText() }

        val root = JSONObject(jsonString)
        val elements = root.getJSONArray("elements")

        // First pass — collect all nodes
        for (i in 0 until elements.length()) {
            val element = elements.getJSONObject(i)
            if (element.getString("type") == "node") {
                val node = Node(
                    id  = element.getLong("id"),
                    lat = element.getDouble("lat"), // Overpass uses lat for latitude
                    lng = element.getDouble("lon") // Overpass uses "lon" not "lng" for longitude
                )
                graph.addNode(node)
            }
        }

        // Second pass — build edges from ways
        for (i in 0 until elements.length()) {
            val element = elements.getJSONObject(i)
            if (element.getString("type") == "way") {
                val tags = element.optJSONObject("tags")
                val highwayType = tags?.optString("highway", "unclassified") ?: "unclassified"

                // Skip excluded road types entirely
                if (highwayType in excludedHighways) continue

                val weightMultiplier = highwayWeights[highwayType] ?: 2.0

                val nodeIds = element.getJSONArray("nodes")

                // Connect consecutive nodes in the way
                for (j in 0 until nodeIds.length() - 1) {
                    val fromId = nodeIds.getLong(j)
                    val toId   = nodeIds.getLong(j + 1)

                    val fromNode = graph.nodes[fromId] ?: continue
                    val toNode   = graph.nodes[toId]   ?: continue

                    val distance = Heuristic.haversine(fromNode, toNode)
                    val weight   = distance * weightMultiplier

                    // Always both directions for walking
                    graph.addEdge(fromNode, toNode, weight)
                    graph.addEdge(toNode, fromNode, weight)
                }
            }
        }

        return graph
    }
}