package de.unisaarland.cs.se.selab.core

import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * PathFinder class to find paths between two [Tile] or [Coordinates] on the map
 *
 * @property tilesByCoordinates a map of [Coordinates] to their corresponding [Tile]
 */
class PathFinder(val tilesByCoordinates: Map<Coordinates, Tile>) {

    /**
     * Finds a path between two [Tile]s on the map, if it exists.
     * The path will only contain [Tile]s for which the given [isValid] function returns true.
     *
     * @param start the starting [Tile]
     * @param end the destination [Tile]
     * @param isValid a function that takes a [Tile] and returns true if it can be part of the path
     * @return [Boolean] represents if a path was find or not
     */
    fun findPath(
        start: Tile,
        end: Tile,
        isValid: (Tile) -> Boolean
    ): Boolean {
        if (!isValid(start)) return false
        if (start.id == end.id) return true

        val queue = ArrayDeque<Tile>()
        val visitedIds = HashSet<Int>()

        queue += start
        visitedIds += start.id

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current.id == end.id) return true

            current.neighbors.values
                .filter { visitedIds.add(it.id) && isValid(it) }
                .forEach { queue += it }
        }
        return false
    }
}
