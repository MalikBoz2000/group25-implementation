package de.unisaarland.cs.se.selab.environment

import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Represents a cloud in the simulation.
 *
 * @property id Unique identifier of the cloud.
 * @property location Current tile where the cloud is located.
 * @property waterAmount Current amount of water in liters.
 * @property duration Number of ticks the cloud has been active.
 * @property maxDuration Maximum number of ticks the cloud can exist.
 * @property moveCount Number of times the cloud has moved.
 */
data class Cloud(
    val id: Int,
    var location: Tile,
    var waterAmount: Int,
    var duration: Int,
    val maxDuration: Int,
    var moveCount: Int = 0
)
