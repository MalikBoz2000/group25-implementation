package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.tile.Tile

/** An incident that makes a FIELD or ROAD into a VILLAGE  */
class CityExpansion(
    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    incidentType: IncidentType,
    private val farmById: MutableMap<Int, Farm>

) : Incident(id, tick, location, radius, incidentType) {

    override fun execute() {
        val affectedTile = location()

        when (affectedTile.category) {
            TileCategory.FIELD -> {
                if (affectedTile.plant != null) {
                    affectedTile.plant = null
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

        farmById.values
            .flatMap { it.machines }
            .find { it.currentLocation == affectedTile }
            ?.isAvailable = false
        // do we need to consider it as broken or not ?
        Logger.logIncident(this, mutableListOf(affectedTile))
    }
}
