package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Incident type representing a drought incident.
 *
 * affects all FIELD and PLANTATION tiles in the given radius
 *
 * other tile types (VILLAGE, FOREST, MEADOW, ROAD, FARMSTEAD) are not affected.
 */
class Drought(

    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    private val tilesByCoordinates: Map<Coordinates, Tile>,
    incidentType: IncidentType
) : Incident(id, tick, location, radius, incidentType) {

    /**
     * executes the drought incident.
     *
     * - sets soil moisture and harvest estimate to 0.
     * - FIELD: removes plant and sets fallow period.
     * - PLANTATION: removes plant and marks it as permanently disabled.
     * - Logs only FIELD and PLANTATION tiles that were affected.
     */
    override fun execute() {
        val affectedTile = location()!!.coordinates

        val affectedNeighbors = affectedTile.getAdjacents(radius()) + affectedTile

        val coordinateToTile = affectedNeighbors.mapNotNull { coordinate ->
            tilesByCoordinates[coordinate]
        }

        val affectedCrops = coordinateToTile.filter {
            it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION
        }

        if (affectedCrops.isEmpty()) return

        affectedCrops.forEach {
                tile ->
            if (tile.category == TileCategory.PLANTATION || tile.category == TileCategory.FIELD) {
                tile.soilMoisture = 0
                tile.plant?.currentHarvestEstimate = 0
            }
            when (tile.category) {
                TileCategory.FIELD -> {
                    if (tile.plant is FieldPlant) { // can be removed
                        val field = tile.plant as FieldPlant
                        field.fallowUntil = tick() + Config.FALLOW_TIME // no idea what should it be
                    }

                    tile.plant = null
                }

                TileCategory.PLANTATION -> {
                    if (tile.plant is PlantationPlant) {
                        val plantation = tile.plant as PlantationPlant
                        plantation.disabled = true // this tile can't be used for rest simulation
                    }

                    tile.plant = null
                }

                else -> {
                    // do nothing for VILLAGE, FOREST, MEADOW , ROAD and FARMSTEAD
                }
            }
        }
        Logger.logIncident(this, affectedCrops.toMutableList())
    }
}
