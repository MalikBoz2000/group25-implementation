package de.unisaarland.cs.se.selab.core

import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile
import java.util.LinkedList

/**
 * PathFinder class to find paths between two [Tile] or [Coordinates] on the map
 */
class PathFinder(val tilesByCoordinates: Map<Coordinates, Tile>) {

    /**
     * Finds a path between two [Tile]s on the map, if it exists.
     * The path will only contain [Tile]s for which the given [isValid] function returns true.
     *
     * @param start the starting [Tile]
     * @param end the destination [Tile]
     * @param isValid a function that takes a [Tile] and returns true if it can be part of the path
     * @return a list of [Tile]s representing the path from start to end, or an empty list if no path exists
     */
    fun findPath(start: Tile, end: Tile, isValid: (Tile) -> Boolean): List<Tile> {
        val queue = LinkedList<MutableList<Tile>>()
        val visited = mutableSetOf<Tile>()

        if (!isValid(start)) return emptyList()
        queue.add(mutableListOf(start))
        visited.add(start)

        while (queue.isNotEmpty()) {
            val path = queue.poll()
            val current = path.last()

            if (current == end) return path

            current.neighbors.values.forEach {
                if (it !in visited && isValid(it)) {
                    visited.add(it)
                    val newPath = path.toMutableList().apply { add(it) }
                    queue.add(newPath)
                }
            }
        }
        return emptyList()
    }

    /**
     * Finds a path between two [Coordinates] on the map, if it exists.
     * The path will only contain [Tile]s for which the given [isValid]
     */
    fun findPath(start: Coordinates, end: Coordinates, isValid: (Tile) -> Boolean): List<Coordinates> {
        val startTile = tilesByCoordinates[start]
        val endTile = tilesByCoordinates[end]

        if (startTile == null || endTile == null) return emptyList()
        return findPath(startTile, endTile, isValid).map { it.coordinates }
    }
}
