package de.unisaarland.cs.se.selab.tile

/**
 * Represents coordinates of an entity in the grid.
 *
 * The coordinates must have the same parity (both even or both odd).
 * Even coordinates can have up to 8 adjacent coordinates (N, S, E, W, NE, NW, SE, SW).
 * Odd coordinates can have up to 4 adjacent coordinates (NE, NW, SE, SW).
 *
 * @param x The x-coordinate of type integer.
 * @param y The y-coordinate of type integer.
 * @throws IllegalArgumentException if the coordinates do not have the same parity or radius is less than 1.
 */
data class Coordinates(val x: Int, val y: Int) {
    private fun isEven(n: Int): Boolean = n and 1 == 0
    private fun isOdd(n: Int): Boolean = !isEven(n)

    /**
     * Returns a set of adjacent coordinates within the specified radius.
     *
     * @param radius The radius within which to find adjacent coordinates.
     * @return A set of adjacent [Coordinates] within the specified radius.
     */
    fun getAdjacents(radius: Int): List<Coordinates> {
        require(hasParity()) { "Coordinates must have the same parity" }
        require(radius >= 0) { "Radius needs to be 0 or more" }
        if (radius == 0) return emptyList()

        val visited = LinkedHashSet<Coordinates>()
        val queue = ArrayDeque<Pair<Coordinates, Int>>()

        queue += this to 0
        visited += this

        while (queue.isNotEmpty()) {
            val (current, dist) = queue.removeFirst()

            if (dist < radius) {
                current.getAdjacents()
                    .filter { visited.add(it) }
                    .forEach { queue += it to dist + 1 }
            }
        }

        return visited.toList() - this
    }

    /**
     * Helper function to recursively find adjacent coordinates.
     *
     * @param coord The current coordinate to find adjacents for.
     * @param radiusLeft The remaining radius to explore.
     * @return A set of adjacent [Coordinates].
     */
    private fun getAdjacents(coord: Coordinates, radiusLeft: Int): List<Coordinates> {
        if (radiusLeft == 1) return coord.getAdjacents()
        if (radiusLeft == 0) return emptyList()

        val adjacents = coord.getAdjacents()
        val result = mutableListOf<Coordinates>()

        for (adj in adjacents) {
            result.addAll(getAdjacents(adj, radiusLeft - 1))
        }
        return result.distinct() - this
    }

    /**
     * Returns the immediate adjacent coordinates based on the parity of the current coordinates.
     *
     * @return A set of immediately adjacent [Coordinates].
     */
    private fun getAdjacents(): List<Coordinates> {
        if (isEven(x) && isEven(y)) {
            return listOf(
                Coordinates(x + 2, y),
                Coordinates(x - 2, y),
                Coordinates(x, y + 2),
                Coordinates(x, y - 2),

                Coordinates(x + 1, y - 1),
                Coordinates(x - 1, y + 1),
                Coordinates(x + 1, y + 1),
                Coordinates(x - 1, y - 1)
            )
        } else {
            return listOf(
                Coordinates(x + 1, y + 1),
                Coordinates(x - 1, y - 1),
                Coordinates(x + 1, y - 1),
                Coordinates(x - 1, y + 1)
            )
        }
    }

    private fun hasParity(): Boolean {
        return isEven(x) && isEven(y) || isOdd(x) && isOdd(y)
    }
}
