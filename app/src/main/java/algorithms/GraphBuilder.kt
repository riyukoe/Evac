package algorithms

import android.content.Context
import org.json.JSONObject

object GraphBuilder {

    // Highway type weights — lower = more preferred
    private val highwayWeights = mapOf(
        "motorway"      to 1.0,
        "trunk"         to 1.2,
        "primary"       to 1.4,
        "secondary"     to 1.6,
        "tertiary"      to 1.8,
        "residential"   to 2.0,
        "service"       to 2.5,
        "unclassified"  to 2.2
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
                    lat = element.getDouble("lat"),
                    lng = element.getDouble("lon") // Overpass uses "lon" not "lng"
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
                val isOneWay = tags?.optString("oneway", "no") == "yes"
                val weightMultiplier = highwayWeights[highwayType] ?: 2.5

                val nodeIds = element.getJSONArray("nodes")

                // Connect consecutive nodes in the way
                for (j in 0 until nodeIds.length() - 1) {
                    val fromId = nodeIds.getLong(j)
                    val toId   = nodeIds.getLong(j + 1)

                    val fromNode = graph.nodes[fromId] ?: continue
                    val toNode   = graph.nodes[toId]   ?: continue

                    val distance = Heuristic.haversine(fromNode, toNode)
                    val weight   = distance * weightMultiplier

                    // Always add forward edge
                    graph.addEdge(fromNode, toNode, weight)

                    // Add reverse edge only if not one-way
                    if (!isOneWay) {
                        graph.addEdge(toNode, fromNode, weight)
                    }
                }
            }
        }

        return graph
    }
}