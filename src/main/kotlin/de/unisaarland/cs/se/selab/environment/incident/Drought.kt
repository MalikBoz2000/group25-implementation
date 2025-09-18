package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/** Droughts are incidents that impact a tile and a specified radius
 around the tile */
class Drought(

    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    private val tilesByCoordinates: Map<Coordinates, Tile>,
    incidentType: IncidentType
) : Incident(id, tick, location, radius, incidentType) {

    override fun execute() {
        val affectedTile = location().coordinates

        val affectedNeighbors = affectedTile.getAdjacents(radius()) + affectedTile

        val coordinateToTile = affectedNeighbors.mapNotNull { coordinate ->
            tilesByCoordinates[coordinate]
        }

        val hasFieldOrPlantation = coordinateToTile.any {
            it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION
        }

        if (!hasFieldOrPlantation) return

        coordinateToTile.forEach {
                tile ->
            if (tile.category == TileCategory.PLANTATION || tile.category == TileCategory.FIELD) {
                tile.soilMoisture = 0
            }
            when (tile.category) {
                TileCategory.FIELD -> {
                    if (tile.plant is FieldPlant) { // can be removed
                        val field = tile.plant as FieldPlant
                        field.fallowUntil = tick() + (2 * 2) // no idea what should it be
                        tile.plant?.currentHarvestEstimate = 0
                    }

                    tile.plant = null
                }

                TileCategory.PLANTATION -> {
                    if (tile.plant is PlantationPlant) {
                        val plantation = tile.plant as PlantationPlant
                        plantation.disabled = true // this tile can't be used for rest simulation
                        tile.plant?.currentHarvestEstimate = 0
                    }

                    tile.plant = null
                }

                else -> {
                    // do nothing for VILLAGE, FOREST, MEADOW , ROAD and FARMSTEAD
                }
            }
        }
        Logger.logIncident(this, coordinateToTile.toMutableList())
    }
}
