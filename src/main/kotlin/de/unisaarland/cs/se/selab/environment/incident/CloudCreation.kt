package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile
import kotlin.math.max
import kotlin.math.min

/**
 * Incident for creating new clouds on a tile and its surrounding radius.
 *
 * - skips VILLAGE tiles.
 * - duration > 0 = limited lifetime, -1 = unlimited.
 * - amount = initial water amount in each new cloud.
 */
class CloudCreation(
    id: Int,
    tick: Int,
    location: Tile,
    val radius: Int,
    incidentType: IncidentType,
    private val cloudsById: MutableMap<Int, Cloud>,
    private val tilesByCoordinates: Map<Coordinates, Tile>,
    private val duration: Int,
    private var amount: Int,

) : Incident(id, tick, location, incidentType) {

    init {
        require(duration > 0 || duration == -1) {
        }
    }

    /**
     * executes the CloudCreation incident.
     *
     * - creates new clouds on the affected tiles (except VILLAGE tiles).
     * - if a cloud already exists, it merges by adding water and adjusting duration.
     * - new clouds get IDs in ascending tile order.
     * - Logs all tiles where clouds were created or merged.
     */
    override fun execute() {
        val affectedTile = location().coordinates
        val affectedNeighbors = affectedTile.getAdjacents(radius) + affectedTile

        val coordinateToTiles = affectedNeighbors.mapNotNull { tilesByCoordinates[it] }
        if (coordinateToTiles.isEmpty()) return
        val affectedTiles =
            coordinateToTiles.sortedBy { it.id }.filter { it.category != TileCategory.VILLAGE }.toMutableList()
//        val createdCloudOnTile = mutableSetOf<Tile>()
        Logger.logIncident(
            this,
            affectedTiles

        )
        // there cannot be multiple clouds created on one tile at the same tick
        affectedTiles.forEach { tile ->
            val existingCloud = cloudsById.values.find { it.location == tile }
            val newCloudId = SimulationData.getNewMaxCloudId()
            val newCloud = Cloud(newCloudId, tile, this.amount, 0, this.duration, 0)
//            if (tile.category == TileCategory.VILLAGE) {
//                Logger.logCloudStuck(newCloud, tile)
//            } else
            if (existingCloud != null) {
                val mergedCloud = merge(existingCloud, newCloud)
                cloudsById[mergedCloud.id] = mergedCloud
                cloudsById.remove(existingCloud.id)
                Logger.logCloudUnion(
                    existingCloud,
                    newCloud,
                    mergedCloud,
                    mergedCloud.waterAmount,
                    mergedCloud.maxDuration,
                    tile
                )
            } else {
                cloudsById[newCloudId] = newCloud
            }
//            createdCloudOnTile.add(tile)
        }
    }

//    private fun getNewDuration(existingCloud: Cloud, newCloud1: Cloud): Int {
//        val remainingOriginal =
//            if (existingCloud.maxDuration == -1) -1 else existingCloud.maxDuration - existingCloud.duration
//        val remainingOther = if (newCloud1.maxDuration == -1) -1 else newCloud1.maxDuration - newCloud1.duration
//        // the below is an actual cloud to add
//        var newRemaining: Int
//        // adding the merged cloud to the map
//        if (remainingOriginal == -1 && remainingOther == -1) {
//            // both are unlimited
//            newRemaining = -1
//        } else if (remainingOther == -1) {
//            // new cloud duration is unlimited so we keep the old duration
//            newRemaining = remainingOriginal
//        } else if (remainingOriginal == -1) {
//            // old cloud duration is unlimited
//            newRemaining = remainingOther
//        } else {
//            // both are limited we take the minimum
//            newRemaining = minOf(remainingOriginal, remainingOther)
//        }
//        return newRemaining
//    }

    private fun merge(original: Cloud, other: Cloud): Cloud {
        val newId = SimulationData.getNewMaxCloudId()
        val newWater = original.waterAmount + other.waterAmount

        fun remainingLifetime(cloud: Cloud): Int {
            return if (cloud.maxDuration == -1) -1 else cloud.maxDuration - cloud.duration
        }

        val originalRemaining = remainingLifetime(original)
        val otherRemaining = remainingLifetime(other)

        val newMaxDuration = when {
            originalRemaining == -1 && otherRemaining == -1 -> -1
            originalRemaining == -1 -> otherRemaining
            otherRemaining == -1 -> originalRemaining
            else -> min(originalRemaining, otherRemaining)
        }

        return Cloud(
            id = newId,
            location = other.location,
            waterAmount = newWater,
            duration = 0, // reset age
            maxDuration = newMaxDuration, // shortest remaining life wins
            moveCount = max(original.moveCount, other.moveCount)
        )
    }
}
