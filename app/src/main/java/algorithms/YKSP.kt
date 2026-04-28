package algorithms

class YKSP {

    private val aStar = AStar()

    fun findKShortestPaths(
        graph: Graph,
        start: Node,
        end: Node,
        k: Int
    ): List<List<Node>> {

        // List of confirmed K shortest paths
        val kShortestPaths = mutableListOf<List<Node>>()

        // Find the first shortest path using A*
        val firstPath = aStar.findPath(graph, start, end)
        if (firstPath.isEmpty()) return emptyList() // no path exists at all
        kShortestPaths.add(firstPath)

        // Candidates for next shortest paths
        val candidates = mutableListOf<Pair<Double, List<Node>>>()

        repeat(k - 1) {
            val latestPath = kShortestPaths.last()

            // Iterate over each node in the latest path except the last
            latestPath.dropLast(1).forEachIndexed { i, spurNode ->
                val rootPath = latestPath.subList(0, i + 1)

                // Collect edges to temporarily remove
                val removedEdges = mutableListOf<Edge>()

                // Remove edges that are part of previous paths with same root
                kShortestPaths.forEach { path ->
                    if (path.size > i + 1 && path.subList(0, i + 1) == rootPath) {
                        val edge = graph.edges[path[i].id]
                            ?.find { it.to.id == path[i + 1].id }
                        if (edge != null && !removedEdges.contains(edge)) {
                            graph.removeEdge(edge)
                            removedEdges.add(edge)
                        }
                    }
                }

                // Remove root path nodes from graph to avoid loops
                val removedNodeEdges = mutableListOf<Edge>()
                rootPath.dropLast(1).forEach { rootNode ->
                    graph.edges[rootNode.id]?.toList()?.forEach { edge ->
                        graph.removeEdge(edge)
                        removedNodeEdges.add(edge)
                    }
                }

                // Find spur path from spur node to end using A*
                val spurPath = aStar.findPath(graph, spurNode, end)

                // Restore all removed edges
                removedEdges.forEach { graph.restoreEdge(it) }
                removedNodeEdges.forEach { graph.restoreEdge(it) }

                if (spurPath.isNotEmpty()) {
                    // Combine root path and spur path
                    val totalPath = rootPath.dropLast(1) + spurPath
                    val totalCost = pathCost(totalPath)

                    // Only add if not already a candidate
                    val alreadyExists = candidates.any { it.second == totalPath }
                    if (!alreadyExists) {
                        candidates.add(Pair(totalCost, totalPath))
                    }
                }
            }

            if (candidates.isEmpty()) return kShortestPaths

            // Pick the candidate with the lowest cost
            candidates.sortBy { it.first }
            kShortestPaths.add(candidates.removeAt(0).second)
        }

        return kShortestPaths
    }

    // Calculate total path cost using Haversine
    private fun pathCost(path: List<Node>): Double {
        var cost = 0.0
        for (i in 0 until path.size - 1) {
            cost += Heuristic.haversine(path[i], path[i + 1])
        }
        return cost
    }
}