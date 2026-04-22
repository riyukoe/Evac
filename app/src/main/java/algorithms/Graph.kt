package algorithms

data class Node(
    val id: Long,
    val lat: Double,
    val lng: Double
)

data class Edge(
    val from: Node,
    val to: Node,
    val weight: Double
)

class Graph {
    val nodes = mutableMapOf<Long, Node>()
    val edges = mutableMapOf<Long, MutableList<Edge>>()

    fun addNode(node: Node) {
        nodes[node.id] = node
    }

    fun addEdge(from: Node, to: Node, weight: Double) {
        edges.getOrPut(from.id) { mutableListOf() }
            .add(Edge(from, to, weight))
    }

    fun removeEdge(edge: Edge) {
        edges[edge.from.id]?.remove(edge)
    }

    fun restoreEdge(edge: Edge) {
        edges.getOrPut(edge.from.id) { mutableListOf() }.add(edge)
    }

    fun getNeighbors(node: Node): List<Edge> {
        return edges[node.id] ?: emptyList()
    }
}