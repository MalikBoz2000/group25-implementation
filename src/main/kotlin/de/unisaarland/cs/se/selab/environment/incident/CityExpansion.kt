package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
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
    private val farmById: MutableMap<Int, Farm>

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
                if (affectedTile.plant != null) {
                    affectedTile.plant = null
                    affectedTile.soilMoisture = 0

                    // do we need to set soil moisture
                    // and harvest to 0 or just ignore as
                    // mentioned in specif
                }
            }

            TileCategory.ROAD -> {
                // nothing there for now
            }

            else -> {
                return
            }
        }
        affectedTile.category = TileCategory.VILLAGE
        affectedTile.airflowDirection = null

        // need to remove the airflow from here

        val machine = farmById.values
            .flatMap { it.machines }
            .find { it.currentLocation == affectedTile }
        if (machine != null) {
            machine.isAvailable = false
        }
        // do we need to consider it as broken or not ?
        Logger.logIncident(this, mutableListOf(affectedTile))
    }
}
