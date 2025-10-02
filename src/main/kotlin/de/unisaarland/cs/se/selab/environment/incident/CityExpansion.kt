package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Incident type representing city expansion.
 *
 * converts a FIELD or ROAD tile into a VILLAGE tile.
 *
 * The tile then behaves as a VILLAGE for the rest of the simulation.
 */
class CityExpansion(
    id: Int,
    tick: Int,
    location: Tile,
    incidentType: IncidentType,
    private val cloudsById: MutableMap<Int, Cloud>,
    private val farmsById: MutableMap<Int, Farm>

) : Incident(id, tick, location, incidentType) {

    /**
     * executes the CityExpansion incident.
     *
     * - transforms the tile into a VILLAGE.
     * - removes plants if it was a FIELD.
     * - marks machines on the tile as unavailable.
     * - Logs the affected tile.
     */
    override fun execute() {
        val affectedTile = location()

        when (affectedTile.category) {
            TileCategory.FIELD -> {
                affectedTile.plant = null
                affectedTile.soilMoisture = 0
                val farm = farmsById[affectedTile.farmId]
                farm?.tiles?.remove(affectedTile)
            }

            TileCategory.ROAD -> {
                // nothing there for now
            }

            else -> {
                return
            }
        }
        affectedTile.category = TileCategory.VILLAGE
        affectedTile.farmId = -1
        affectedTile.airflowDirection = null
        affectedTile.missedActions.clear()
        affectedTile.incidentsApplied.clear()

        // need to remove the airflow from here

//        farmById.values
//            .flatMap { it.machines }
//            .filter { it.currentLocation == affectedTile }
//            .forEach { it.isAvailable = false }
        // do we need to consider it as broken or not ?
        Logger.logIncident(this, mutableListOf(affectedTile))

        val cloudsToRemove = cloudsById.values
            .filter { it.location == affectedTile }
            .map { it.id }

        cloudsToRemove.forEach { cloudId ->
            val cloud = cloudsById[cloudId]
            if (cloud != null) {
                Logger.logCloudStuck(cloud, affectedTile)
                cloudsById.remove(cloudId) // This is now safe
                Logger.logDissipation(cloud, affectedTile)
            }
        }
    }
}
