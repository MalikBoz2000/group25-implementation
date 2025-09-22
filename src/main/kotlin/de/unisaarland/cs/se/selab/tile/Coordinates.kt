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

    /**
     * Returns a set of adjacent coordinates within the specified radius.
     *
     * @param radius The radius within which to find adjacent coordinates. Must be equal or greater than 1.
     * @return A set of adjacent [Coordinates] within the specified radius.
     */
    fun getAdjacents(radius: Int): Set<Coordinates> {
        require(radius >= 1) { "Radius must be at least 1" }
        require(hasParity()) { "Coordinates must have the same parity" }

        return getAdjacents(this, radius)
    }

    /**
     * Helper function to recursively find adjacent coordinates.
     *
     * @param coord The current coordinate to find adjacents for.
     * @param radiusLeft The remaining radius to explore.
     * @return A set of adjacent [Coordinates].
     */
    private fun getAdjacents(coord: Coordinates, radiusLeft: Int): Set<Coordinates> {
        if (radiusLeft == 1) return coord.getAdjacents()
        if (radiusLeft == 0) return emptySet()

        val adjacents = getAdjacents()
        val result = mutableSetOf<Coordinates>()

        for (adj in adjacents) {
            result.addAll(getAdjacents(adj, radiusLeft - 1))
        }
        return result - this
    }

    /**
     * Returns the immediate adjacent coordinates based on the parity of the current coordinates.
     *
     * @return A set of immediately adjacent [Coordinates].
     */
    private fun getAdjacents(): Set<Coordinates> {
        if (x % 2 == 0 && y % 2 == 0) {
            return setOf(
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
            return setOf(
                Coordinates(x + 1, y + 1),
                Coordinates(x - 1, y - 1),
                Coordinates(x + 1, y - 1),
                Coordinates(x - 1, y + 1)
            )
        }
    }

    private fun hasParity(): Boolean {
        return x % 2 == y % 2
    }
}
