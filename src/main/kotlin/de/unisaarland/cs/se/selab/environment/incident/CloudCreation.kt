package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config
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
    radius: Int,
    incidentType: IncidentType,
    private val cloudsById: MutableMap<Int, Cloud>,
    private val tilesByCoordinates: Map<Coordinates, Tile>,
    private val duration: Int,
    private var amount: Int,

) : Incident(id, tick, location, radius, incidentType) {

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
        val affectedTile = location()!!.coordinates
        val affectedNeighbors = affectedTile.getAdjacents(radius()) + affectedTile

        val coordinateToTiles = affectedNeighbors.mapNotNull { tilesByCoordinates[it] }

        val validTiles = coordinateToTiles.filter { it.category != TileCategory.VILLAGE }
        if (validTiles.isEmpty()) return

        val createdCloudOnTile = mutableSetOf<Tile>()
        // there cannot be multiple clouds created on one tile at the same tick

        // starting ID
        var newCloudId = SimulationData.getNewMaxCloudId()

        validTiles.sortedBy { it.id }.forEach { tile ->
            val existingCloud = cloudsById.values.find { it.location == tile }
            if (existingCloud != null) {
                existingCloud.waterAmount += this.amount

                if (this.duration == -1 && existingCloud.duration == -1) {
                    // both are unlimited
                    existingCloud.duration = -1
                } else if (this.duration == -1) {
                    // new cloud duration is unlimited so we keep the old duration
                } else if (existingCloud.duration == -1) {
                    // old cloud duration is unlimited
                    existingCloud.duration = this.duration
                } else {
                    // both are limited we take the minimum
                    existingCloud.duration = minOf(this.duration, existingCloud.duration)
                }
            } else {
                val newCloud = Cloud(newCloudId, tile, this.amount, this.duration, Config.MAX_MOVES_CLOUD, 0)
                cloudsById[newCloudId] = newCloud
                newCloudId++
            }
            createdCloudOnTile.add(tile)
        }
        Logger.logIncident(this, createdCloudOnTile.toMutableList())
    }
}
