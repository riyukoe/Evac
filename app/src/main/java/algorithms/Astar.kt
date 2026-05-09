package algorithms

import java.util.PriorityQueue

class AStar {

    data class NodeRecord(
        val node: Node,
        val gCost: Double, // actual cost from start
        val fCost: Double  // gCost + heuristic
    ) : Comparable<NodeRecord> {
        override fun compareTo(other: NodeRecord) = compareValuesBy(this, other) { it.fCost }
    }

    fun findPath(
        graph: Graph,
        start: Node,
        end: Node,
        avoidNodes: Set<Long> = emptySet()
    ): List<Node> {

        // Open set — nodes to be evaluated
        val openSet = PriorityQueue<NodeRecord>()

        // Track best gCost for each node
        val gCosts = mutableMapOf<Long, Double>()

        // Track path — where each node came from
        val cameFrom = mutableMapOf<Long, Node>()

        // Track visited nodes
        val closedSet = mutableSetOf<Long>()

        // Initialize with start node
        gCosts[start.id] = 0.0
        openSet.add(NodeRecord(
            node = start,
            gCost = 0.0,
            fCost = Heuristic.haversine(start, end)
        ))

        while (openSet.isNotEmpty()) {
            val current = openSet.poll()

            // Reached the destination
            if (current.node.id == end.id) {
                return reconstructPath(cameFrom, end)
            }

            // Skip if already visited
            if (current.node.id in closedSet) continue
            closedSet.add(current.node.id)

            // Evaluate neighbors
            graph.getNeighbors(current.node).forEach { edge ->
                val neighbor = edge.to

                if (neighbor.id in avoidNodes) return@forEach
                if (neighbor.id in closedSet) return@forEach

                val tentativeGCost = (gCosts[current.node.id] ?: Double.MAX_VALUE) + edge.weight

                if (tentativeGCost < (gCosts[neighbor.id] ?: Double.MAX_VALUE)) {
                    // Found a better path to neighbor
                    gCosts[neighbor.id] = tentativeGCost
                    cameFrom[neighbor.id] = current.node

                    openSet.add(NodeRecord(
                        node = neighbor,
                        gCost = tentativeGCost,
                        fCost = tentativeGCost + Heuristic.haversine(neighbor, end)
                    ))
                }
            }
        }
        // No path found
        return emptyList()
    }

    private fun reconstructPath(
        cameFrom: Map<Long, Node>,
        end: Node
    ): List<Node> {
        val path = mutableListOf<Node>()
        var current: Node? = end

        while (current != null) {
            path.add(0, current)
            current = cameFrom[current.id]
        }

        return path
    }
}