package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile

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

        val validTiles = coordinateToTiles.filter { it.category != TileCategory.VILLAGE }
        if (validTiles.isEmpty()) return

//        val createdCloudOnTile = mutableSetOf<Tile>()
        Logger.logIncident(this, validTiles.sortedBy { it.id }.toMutableList())
        // there cannot be multiple clouds created on one tile at the same tick
        validTiles.sortedBy { it.id }.forEach { tile ->
            val existingCloud = cloudsById.values.find { it.location == tile }
            if (existingCloud != null) {
                var newCloudId = SimulationData.getNewMaxCloudId()
                val newCloud1 = Cloud(newCloudId, tile, this.amount, 0, this.duration, 0)

                val newAmount = newCloud1.waterAmount + existingCloud.waterAmount
                val newRemaining = getNewDuration(existingCloud, newCloud1)
                newCloudId = SimulationData.getNewMaxCloudId()
                val newCloud2 = Cloud(newCloudId, tile, newAmount, 0, newRemaining, 0)
                // removing the old cloud from the map
                cloudsById.remove(existingCloud.id)
                cloudsById[newCloud2.id] = newCloud2
                Logger.logCloudUnion(
                    existingCloud,
                    newCloud1,
                    newCloud2,
                    newCloud2.waterAmount,
                    newCloud2.maxDuration,
                    tile
                )
            } else {
                val newCloudId = SimulationData.getNewMaxCloudId()
                val newCloud = Cloud(newCloudId, tile, this.amount, 0, this.duration, 0)
                cloudsById[newCloudId] = newCloud
            }
//            createdCloudOnTile.add(tile)
        }
    }
    private fun getNewDuration(existingCloud: Cloud, newCloud1: Cloud): Int {
        val remainingOriginal =
            if (existingCloud.maxDuration == -1) -1 else existingCloud.maxDuration - existingCloud.duration
        val remainingOther = if (newCloud1.maxDuration == -1) -1 else newCloud1.maxDuration - newCloud1.duration
        // the below is an actual cloud to add
        var newRemaining: Int
        // adding the merged cloud to the map
        if (remainingOriginal == -1 && remainingOther == -1) {
            // both are unlimited
            newRemaining = -1
        } else if (remainingOther == -1) {
            // new cloud duration is unlimited so we keep the old duration
            newRemaining = remainingOriginal
        } else if (remainingOriginal == -1) {
            // old cloud duration is unlimited
            newRemaining = remainingOther
        } else {
            // both are limited we take the minimum
            newRemaining = minOf(remainingOriginal, remainingOther)
        }
        return newRemaining
    }
}
