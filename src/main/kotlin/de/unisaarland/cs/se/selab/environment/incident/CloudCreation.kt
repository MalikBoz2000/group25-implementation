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

                // the below is an actual cloud to add
                newCloudId = SimulationData.getNewMaxCloudId()
                val newCloud2 = Cloud(newCloudId, tile, this.amount, 0, this.duration, 0)
                newCloud2.waterAmount = newCloud1.waterAmount + existingCloud.waterAmount
                // removing the old cloud from the map
                cloudsById.remove(existingCloud.id)
                // adding the merged cloud to the map
                cloudsById[newCloud2.id] = newCloud2
                if (newCloud1.duration == -1 && existingCloud.duration == -1) {
                    // both are unlimited
                    newCloud2.duration = -1
                } else if (newCloud1.duration == -1) {
                    // new cloud duration is unlimited so we keep the old duration
                    newCloud2.duration = existingCloud.duration
                } else if (existingCloud.duration == -1) {
                    // old cloud duration is unlimited
                    newCloud2.duration = newCloud1.duration
                } else {
                    // both are limited we take the minimum
                    newCloud2.duration = minOf(newCloud1.duration, existingCloud.duration)
                }
                Logger.logCloudUnion(
                    existingCloud,
                    newCloud1,
                    newCloud2,
                    newCloud2.waterAmount,
                    newCloud2.duration,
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
}
